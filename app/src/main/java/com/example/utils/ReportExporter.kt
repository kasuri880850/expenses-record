package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.Transaction
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

    fun generatePdfReport(
        context: Context,
        transactions: List<Transaction>,
        monthlyLimit: Double,
        currencySymbol: String
    ): File? {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Paper dimensions
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val textPaint = Paint().apply {
                color = Color.BLACK
                textSize = 12f
                isAntiAlias = true
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }

            val titlePaint = Paint().apply {
                color = Color.rgb(10, 25, 47) // Custom deep indigo
                textSize = 24f
                isAntiAlias = true
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            val headerPaint = Paint().apply {
                color = Color.rgb(10, 25, 47)
                textSize = 14f
                isAntiAlias = true
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            val subTitlePaint = Paint().apply {
                color = Color.GRAY
                textSize = 11f
                isAntiAlias = true
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            }

            val tableHeaderPaint = Paint().apply {
                color = Color.rgb(33, 33, 33)
                textSize = 11f
                isAntiAlias = true
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            // Draw header card background
            val headerBgPaint = Paint().apply {
                color = Color.rgb(240, 244, 248)
                style = Paint.Style.FILL
            }
            canvas.drawRect(30f, 30f, 565f, 185f, headerBgPaint)

            // Header titles
            canvas.drawText("Monthly Financial Report", 50f, 75f, titlePaint)
            val dateStr = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
            canvas.drawText("Statement Period: $dateStr", 50f, 100f, subTitlePaint)

            // Calculations
            val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount }
            val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount }
            val netSavings = totalIncome - totalExpense
            val budgetStatus = if (totalExpense > monthlyLimit) "OVER BUDGET" else "WITHIN BUDGET"

            // Col 1 Summary metrics
            canvas.drawText("Total Income: $currencySymbol${String.format("%.2f", totalIncome)}", 50f, 135f, headerPaint)
            canvas.drawText("Total Expenses: $currencySymbol${String.format("%.2f", totalExpense)}", 50f, 160f, headerPaint)

            // Col 2 Summary metrics
            canvas.drawText("Net Balance: $currencySymbol${String.format("%.2f", netSavings)}", 300f, 135f, headerPaint)
            canvas.drawText("Budget Status: $budgetStatus", 300f, 160f, headerPaint)

            // Draw Section Title
            canvas.drawText("Transaction Ledger", 30f, 220f, headerPaint)

            // Table headers
            canvas.drawText("Date", 35f, 245f, tableHeaderPaint)
            canvas.drawText("Description", 130f, 245f, tableHeaderPaint)
            canvas.drawText("Category", 300f, 245f, tableHeaderPaint)
            canvas.drawText("Type", 400f, 245f, tableHeaderPaint)
            canvas.drawText("Amount", 480f, 245f, tableHeaderPaint)

            // Heavy divider line
            val dividerPaint = Paint().apply {
                color = Color.rgb(33, 33, 33)
                strokeWidth = 1.5f
            }
            canvas.drawLine(30f, 252f, 565f, 252f, dividerPaint)

            var y = 275f
            val maxY = 800f
            val rowLinePaint = Paint().apply {
                color = Color.rgb(220, 220, 220)
                strokeWidth = 0.5f
            }

            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

            for (tx in transactions) {
                if (y > maxY) {
                    canvas.drawText("... and more transactions truncated for preview ...", 180f, y, subTitlePaint)
                    break
                }

                // Date
                canvas.drawText(sdf.format(Date(tx.timestamp)), 35f, y, textPaint)

                // Title (capped at 22 chars)
                val shortTitle = if (tx.title.length > 22) tx.title.take(19) + "..." else tx.title
                canvas.drawText(shortTitle, 130f, y, textPaint)

                // Category
                canvas.drawText(tx.category, 300f, y, textPaint)

                // Type
                val typeTxt = if (tx.isIncome) "Income" else "Expense"
                val typeColorPaint = Paint(textPaint).apply {
                    color = if (tx.isIncome) Color.rgb(46, 125, 50) else Color.rgb(198, 40, 40)
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                canvas.drawText(typeTxt, 400f, y, typeColorPaint)

                // Amount
                val amtTxt = "${if (tx.isIncome) "+" else "-"}$currencySymbol${String.format("%.2f", tx.amount)}"
                canvas.drawText(amtTxt, 480f, y, typeColorPaint)

                // Divider line
                canvas.drawLine(30f, y + 8f, 565f, y + 8f, rowLinePaint)
                y += 28f
            }

            pdfDocument.finishPage(page)

            val reportsDir = File(context.cacheDir, "reports")
            if (!reportsDir.exists()) {
                reportsDir.mkdirs()
            }
            val reportFile = File(reportsDir, "Financial_Report_${System.currentTimeMillis()}.pdf")
            val fos = FileOutputStream(reportFile)
            pdfDocument.writeTo(fos)
            pdfDocument.close()
            fos.close()
            return reportFile
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun sharePdfReport(context: Context, pdfFile: File, recipientEmail: String) {
        try {
            val contentUri = FileProvider.getUriForFile(
                context,
                "com.example.fileprovider",
                pdfFile
            )

            val emailIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_EMAIL, arrayOf(recipientEmail))
                putExtra(Intent.EXTRA_SUBJECT, "Monthly Expense Report - ${SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())}")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Hi,\n\nPlease find attached the monthly financial ledger generated by Expense Tracker App.\n\nBest regards,\nMy Expense Tracker"
                )
                putExtra(Intent.EXTRA_STREAM, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            // Create selector intent
            val shareIntent = Intent.createChooser(emailIntent, "Send financial ledger via:")
            shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(shareIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun sharePlainTextReport(context: Context, transactions: List<Transaction>, budgetConfig: com.example.data.BudgetConfig) {
        try {
            val currency = budgetConfig.currency
            val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount }
            val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount }
            val balance = totalIncome - totalExpense
            val budgetStatus = if (totalExpense > budgetConfig.monthlyLimit) "OVER BUDGET" else "Within Limit"
            
            val builder = StringBuilder()
            builder.append("=== EXPENSE TRACKER FINANCIAL REPORT ===\n")
            builder.append("Period: ${SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())}\n\n")
            builder.append("--- SUMMARY STATISTICS ---\n")
            builder.append("Monthly Budget Limit: $currency${String.format("%.2f", budgetConfig.monthlyLimit)}\n")
            builder.append("Total Income:         $currency${String.format("%.2f", totalIncome)}\n")
            builder.append("Total Expenses:       $currency${String.format("%.2f", totalExpense)}\n")
            builder.append("Remaining Balance:    $currency${String.format("%.2f", balance)}\n")
            builder.append("Budget Status:        $budgetStatus\n\n")
            builder.append("--- TRANSACTION LEDGER ---\n")
            
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            transactions.forEach { tx ->
                val prefix = if (tx.isIncome) "[INCOME]" else "[EXPENSE]"
                builder.append("${sdf.format(Date(tx.timestamp))} | $prefix ${tx.title} (${tx.category}) - $currency${String.format("%.2f", tx.amount)}\n")
            }
            
            val textIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_EMAIL, arrayOf(budgetConfig.emailRecipient))
                putExtra(Intent.EXTRA_SUBJECT, "Financial Summary report")
                putExtra(Intent.EXTRA_TEXT, builder.toString())
            }
            val shareIntent = Intent.createChooser(textIntent, "Share summary report:")
            shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(shareIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
