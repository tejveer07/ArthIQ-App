package com.arthiq.app.ui.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.arthiq.app.data.model.Expense
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object ExportUtils {

    fun exportExpensesToCsv(context: Context, expenses: List<Expense>, onComplete: (Boolean, String?) -> Unit) {
        try {
            // Create CSV content
            val csv = StringBuilder()
            csv.append("Date,Title,Category,Amount,Merchant,Description,Recurring\n")

            expenses.forEach { expense ->
                csv.append("${expense.expenseDate},")
                csv.append("\"${expense.title}\",")
                csv.append("${expense.category},")
                csv.append("${expense.amount},")
                csv.append("\"${expense.merchant ?: ""}\",")
                csv.append("\"${expense.description ?: ""}\",")
                csv.append("${expense.recurring}\n")
            }

            // Create file
            val fileName = "arthiq_expenses_${System.currentTimeMillis()}.csv"
            val exportsDir = File(context.getExternalFilesDir(null), "exports")
            if (!exportsDir.exists()) {
                exportsDir.mkdirs()
            }

            val file = File(exportsDir, fileName)
            file.writeText(csv.toString())

            // Share file
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "arthIQ Expenses Export")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(shareIntent, "Export Expenses"))
            onComplete(true, fileName)

        } catch (e: Exception) {
            e.printStackTrace()
            onComplete(false, e.message)
        }
    }

    fun exportExpensesToPdf(context: Context, expenses: List<Expense>, userName: String, onComplete: (Boolean, String?) -> Unit) {
        // We'll implement this next if you want PDF export
        onComplete(false, "PDF export coming soon!")
    }
}
