package com.thewizrd.common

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
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.thewizrd.common.databinding.FragmentLogsBottomSheetBinding
import com.thewizrd.common.databinding.LayoutLogListItemBinding
import com.thewizrd.shared_resources.utils.Logger
import java.io.File
import java.io.FileOutputStream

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