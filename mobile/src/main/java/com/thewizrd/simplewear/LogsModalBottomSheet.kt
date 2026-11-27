package com.thewizrd.simplewear

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.wearable.ChannelClient
import com.google.android.gms.wearable.Wearable
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.thewizrd.shared_resources.helpers.WearableHelper
import com.thewizrd.shared_resources.utils.Logger
import com.thewizrd.shared_resources.utils.bytesToString
import com.thewizrd.simplewear.databinding.FragmentLogsBottomSheetBinding
import com.thewizrd.simplewear.databinding.LayoutLogListItemBinding
import com.thewizrd.simplewear.wearable.WearableManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

abstract class BaseLogsModalBottomSheet : BottomSheetDialogFragment() {
    protected lateinit var logsIntentLauncher: ActivityResultLauncher<String>
    protected var mLogFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        logsIntentLauncher =
            registerForActivityResult(ActivityResultContracts.CreateDocument("text/*")) { uri ->
                if (uri != null) {
                    mLogFile?.let { file ->
                        runCatching {
                            val docFile = DocumentFile.fromSingleUri(requireContext(), uri)!!
                            requireContext().contentResolver.openFileDescriptor(docFile.uri, "w")!!
                                .use { pfd ->
                                    val fs = FileOutputStream(pfd.fileDescriptor)
                                    file.inputStream().use {
                                        it.copyTo(fs)
                                    }
                                }
                            Toast.makeText(requireContext(), "File saved", Toast.LENGTH_SHORT)
                                .show()
                        }.onFailure {
                            Logger.error(LogsModalBottomSheet.TAG, it, "Error saving log")
                            context?.let { ctx ->
                                Toast.makeText(ctx, "Error saving log!", Toast.LENGTH_SHORT).show()
                            }
                        }
                        file.delete()
                        dismiss()
                    }
                } else {
                    mLogFile?.delete()
                    dismiss()
                }
            }
    }
}

class LogsModalBottomSheet : BaseLogsModalBottomSheet() {
    companion object {
        const val TAG = "LogsModalBottomSheet"
    }

    private lateinit var binding: FragmentLogsBottomSheetBinding
    private lateinit var adapter: LogsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLogsBottomSheetBinding.inflate(inflater, container, false)
        adapter = LogsAdapter { file ->
            logsIntentLauncher.launch(file.name)
            mLogFile = file
            dismiss()
        }
        binding.recyclerView.adapter = adapter
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = view.context.applicationContext

        runCatching {
            val logsDirectory = File(ctx.getExternalFilesDir(null).toString() + "/logs")
            val logFiles = logsDirectory.listFiles()

            if (logFiles.isNullOrEmpty()) {
                binding.recyclerView.isGone = true
                binding.noLogsText.isVisible = true
                return@runCatching
            }

            binding.recyclerView.isVisible = true
            binding.noLogsText.isGone = true

            logFiles.sortByDescending { it.name }

            val logFileArr = logFiles.toList()
            adapter.submitList(logFileArr)
        }
    }

    private class FileDiffCallback : DiffUtil.ItemCallback<File>() {
        override fun areItemsTheSame(oldItem: File, newItem: File): Boolean =
            oldItem.absolutePath == newItem.absolutePath

        override fun areContentsTheSame(oldItem: File, newItem: File): Boolean =
            oldItem.length() == newItem.length()
    }

    private class LogsAdapter(private val onClick: (File) -> Unit) :
        ListAdapter<File, LogsAdapterViewHolder>(FileDiffCallback()) {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogsAdapterViewHolder {
            val binding =
                LayoutLogListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return LogsAdapterViewHolder(binding)
        }

        override fun onBindViewHolder(holder: LogsAdapterViewHolder, position: Int) {
            val file = getItem(position)
            holder.bindItem(file, onClick)
        }
    }

    private class LogsAdapterViewHolder(private val binding: LayoutLogListItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bindItem(file: File, onClick: (File) -> Unit) {
            binding.logName.text = file.name
            binding.root.setOnClickListener { onClick(file) }
        }
    }
}

class WearLogsModalBottomSheet : BaseLogsModalBottomSheet() {
    companion object {
        const val TAG = "WearLogsModalBottomSheet"
    }

    private lateinit var wearableManager: WearableManager
    private lateinit var binding: FragmentLogsBottomSheetBinding
    private lateinit var adapter: WearLogsAdapter

    private val fileSizeMap = mutableMapOf<String, Long>()

    private var downloadJob: Job? = null
    private var downloadChannel: ChannelClient.Channel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wearableManager = WearableManager(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLogsBottomSheetBinding.inflate(inflater, container, false)
        adapter = WearLogsAdapter { file ->
            downloadWearLog(file)
        }
        binding.recyclerView.adapter = adapter

        binding.cancelButton.setOnClickListener {
            downloadJob?.cancel()
        }
        
        return binding.root
    }

    @SuppressLint("SetTextI18n")
    private fun downloadWearLog(fileName: String) {
        showProgressView(true)
        binding.cancelButton.isVisible = true

        binding.progressText.text = getString(R.string.message_connecting)
        binding.progressBar.isIndeterminate = true

        downloadJob = lifecycleScope.launch {
            val channelClient = Wearable.getChannelClient(requireContext())
            var channel: ChannelClient.Channel? = null
            var progressJob: Job? = null

            try {
                channel = wearableManager.openChannel(
                    nodeID = null,
                    "${WearableHelper.DebugLogsPath}/$fileName"
                )

                if (channel == null) {
                    showError(getString(R.string.error_log_no_wear_device))
                    return@launch
                }

                val destFile = File(requireContext().cacheDir, "wearlogs/$fileName")
                if (!destFile.parentFile!!.exists()) {
                    destFile.parentFile!!.mkdirs()
                }

                downloadChannel = channel

                val fileSize = fileSizeMap[fileName] ?: 0L
                binding.progressText.text = getString(R.string.message_downloading_log, fileName)
                binding.progressBar.isIndeterminate = false
                binding.progressBar.max = 100
                binding.progressBar.progress = 0
                binding.progressPercent.isVisible = true
                binding.progressPercent.text = "0%"

                if (fileSize > 0) {
                    progressJob = launch(Dispatchers.IO) {
                        while (isActive) {
                            val currentSize = destFile.length()
                            val progress = ((currentSize.toDouble() / fileSize) * 100).toInt()
                            withContext(Dispatchers.Main) {
                                binding.progressBar.setProgressCompat(progress, true)
                                binding.progressPercent.text = "$progress%"
                            }
                            delay(100.milliseconds)
                        }
                    }
                }

                suspendCancellableCoroutine { continuation ->
                    val callback = object : ChannelClient.ChannelCallback() {
                        override fun onChannelClosed(
                            closedChannel: ChannelClient.Channel,
                            closeReason: Int,
                            appSpecificErrorCode: Int
                        ) {
                            if (closedChannel.path == channel.path) {
                                channelClient.unregisterChannelCallback(channel, this)
                                if (continuation.isActive) continuation.resumeWithException(
                                    Exception("Download failed with reason: $closeReason")
                                )
                            }
                        }

                        override fun onInputClosed(
                            closedChannel: ChannelClient.Channel,
                            closeReason: Int,
                            appSpecificErrorCode: Int
                        ) {
                            if (closedChannel.path == channel.path) {
                                channelClient.unregisterChannelCallback(channel, this)
                                if (closeReason == CLOSE_REASON_NORMAL) {
                                    if (continuation.isActive) continuation.resume(Unit)
                                } else {
                                    if (continuation.isActive) continuation.resumeWithException(
                                        Exception("Download failed with reason: $closeReason")
                                    )
                                }
                            }
                        }
                    }

                    continuation.invokeOnCancellation {
                        channelClient.unregisterChannelCallback(channel, callback)
                        channelClient.close(channel)
                    }

                    channelClient.registerChannelCallback(channel, callback)
                    val uri = Uri.fromFile(destFile)
                    channelClient.receiveFile(channel, uri, false)
                }

                progressJob?.cancel()
                binding.progressBar.progress = 100
                binding.progressPercent.text = "100%"

                delay(250.milliseconds)

                mLogFile = destFile
                binding.progressContainer.isGone = true
                binding.progressPercent.isGone = true

                val outputName = if (fileName.contains(".")) {
                    val index = fileName.lastIndexOf(".")
                    fileName.substring(0, index) + ".wear" + fileName.substring(index)
                } else {
                    "$fileName.wear"
                }
                logsIntentLauncher.launch(outputName)
            } catch (e: CancellationException) {
                // Cancelled by user
                progressJob?.cancel()
                channel?.let { channelClient.close(it) }
                binding.progressContainer.isGone = true
                binding.recyclerView.isVisible = true
            } catch (e: Exception) {
                Logger.error(TAG, e, "Error downloading log")
                showError(getString(R.string.error_log_download_failed))
                progressJob?.cancel()
                channel?.let { channelClient.close(it) }
            }
        }
    }

    private fun showProgressView(show: Boolean) {
        binding.progressContainer.isVisible = show
        binding.recyclerView.isGone = show

        if (show) {
            binding.noLogsText.isGone = true
            binding.errorText.isGone = true
        }
    }

    private fun showError(message: String) {
        showProgressView(false)
        binding.recyclerView.isGone = true
        binding.errorText.isVisible = true
        binding.errorText.text = message
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showProgressView(true)
        binding.subtitle.isGone = true
        binding.cancelButton.isGone = true
        binding.progressText.text = getString(R.string.message_getting_logs)

        lifecycleScope.launch {
            val node = wearableManager.getNearestWearDeviceWithApp()

            if (node?.displayName != null) {
                binding.subtitle.text = node.displayName
                binding.subtitle.isVisible = true
            }

            var logsFiles: String? = null
            try {
                withTimeout(10.seconds) {
                    logsFiles = wearableManager.sendRequest(
                        nodeID = node?.id,
                        WearableHelper.DebugLogsPath,
                        null
                    )?.bytesToString()
                }
            } catch (e: TimeoutCancellationException) {
                binding.progressContainer.isGone = true
                showError(getString(R.string.error_log_download_timeout))
                return@launch
            }

            binding.progressContainer.isGone = true

            val logFileArr = logsFiles?.split(",")?.filter { it.isNotBlank() }?.map {
                val parts = it.split(":")
                val name = parts[0]
                val size = parts.getOrNull(1)?.toLongOrNull() ?: 0L
                fileSizeMap[name] = size
                name
            } ?: emptyList()

            withContext(Dispatchers.Main.immediate) {
                showProgressView(false)

                if (logFileArr.isEmpty()) {
                    binding.recyclerView.isGone = true
                    binding.noLogsText.isVisible = true
                    return@withContext
                }

                binding.noLogsText.isGone = true
                adapter.submitList(logFileArr)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        wearableManager.unregister()
        mLogFile?.delete()
    }

    private class StringDiffCallback : DiffUtil.ItemCallback<String>() {
        override fun areItemsTheSame(oldItem: String, newItem: String): Boolean = oldItem == newItem
        override fun areContentsTheSame(oldItem: String, newItem: String): Boolean =
            oldItem == newItem
    }

    private class WearLogsAdapter(private val onClick: (String) -> Unit) :
        ListAdapter<String, LogsAdapterViewHolder>(StringDiffCallback()) {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogsAdapterViewHolder {
            val binding =
                LayoutLogListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return LogsAdapterViewHolder(binding)
        }

        override fun onBindViewHolder(holder: LogsAdapterViewHolder, position: Int) {
            val file = getItem(position)
            holder.bindItem(file, onClick)
        }
    }

    private class LogsAdapterViewHolder(private val binding: LayoutLogListItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bindItem(file: String, onClick: (String) -> Unit) {
            binding.logName.text = file
            binding.root.setOnClickListener { onClick(file) }
        }
    }
}