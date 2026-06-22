package com.example.clipboardviewer

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.clipboardviewer.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 按钮事件
        binding.btnRefresh.setOnClickListener { showClipboard() }

        binding.btnClear.setOnClickListener { clearClipboard() }

        // 复制当前显示的内容（便于从只读视图重新写回剪贴板）
        binding.btnCopy.setOnClickListener {
            val text = binding.tvContent.text.toString()
            if (text.isNotEmpty() && text != getString(R.string.empty_clipboard)) {
                val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("text", text))
                toast(R.string.copied)
            } else {
                toast(R.string.nothing_to_copy)
            }
        }

        showClipboard()
    }

    // 回到前台时自动刷新（用户可能在其他 App 复制了新内容）
    override fun onResume() {
        super.onResume()
        showClipboard()
    }

    private fun showClipboard() {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val text = clipboard.primaryClip
            ?.getItemAt(0)
            ?.coerceToText(this)
            ?.toString()

        if (text.isNullOrEmpty()) {
            binding.tvContent.text = getString(R.string.empty_clipboard)
            binding.tvContent.alpha = 0.45f
            binding.tvInfo.text = getString(R.string.info_empty)
        } else {
            binding.tvContent.text = text
            binding.tvContent.alpha = 1f
            val charCount = text.length
            val lineCount = text.count { it == '\n' } + 1
            binding.tvInfo.text = getString(R.string.info_format, charCount, lineCount)
        }
    }

    private fun clearClipboard() {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // Android 9+ 提供官方清空 API
            clipboard.clearPrimaryClip()
        } else {
            // 低版本用空内容覆盖
            clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
        }
        toast(R.string.cleared)
        showClipboard()
    }

    private fun toast(resId: Int) {
        Toast.makeText(this, resId, Toast.LENGTH_SHORT).show()
    }
}
