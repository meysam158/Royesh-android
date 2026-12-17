package org.isoron.uhabits.utils

import android.content.Context
import androidx.appcompat.app.AlertDialog
import org.isoron.uhabits.R

fun showHelpDialog(context: Context) {
    AlertDialog.Builder(context)
        .setTitle(R.string.help)
        .setMessage(R.string.help_body)
        .setPositiveButton(android.R.string.ok, null)
        .show()
}
