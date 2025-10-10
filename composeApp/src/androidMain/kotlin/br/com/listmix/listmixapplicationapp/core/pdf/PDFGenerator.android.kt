package br.com.listmix.listmixapplicationapp.core.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import androidx.core.graphics.toColorInt
import br.com.listmix.listmixapplicationapp.order.pdf.data.OrderPDFData
import co.touchlab.kermit.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * Implementação Android da geração de PDF para pedidos
 */
actual class PDFGenerator : KoinComponent {
    private val context: Context by inject()
    private val logger = Logger.withTag("PDFGenerator")

    actual suspend fun generateAndShowOrderPDF(orderData: OrderPDFData): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val pdfPath = generateOrderPDF(orderData).getOrThrow()
                openPDF(pdfPath)
                Result.success("PDF gerado e aberto com sucesso")
            } catch (e: Exception) {
                logger.e { "Erro ao gerar e mostrar PDF: ${e.message}" }
                Result.failure(e)
            }
        }

    actual suspend fun generateOrderPDF(orderData: OrderPDFData): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                logger.i { "Iniciando geração de PDF para pedido ${orderData.orderId}" }

                val pdfDocument = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                var currentPage = pdfDocument.startPage(pageInfo)
                var currentCanvas = currentPage.canvas

                // Configurações de margens e espaçamento
                val leftMargin = 50f
                val rightMargin = 545f
                val lineHeight = 20f

                // Configurações de Paint
                val titlePaint = Paint().apply {
                    isAntiAlias = true
                    textSize = 18f
                    isFakeBoldText = true
                }

                val headerPaint = Paint().apply {
                    isAntiAlias = true
                    textSize = 14f
                    isFakeBoldText = true
                }

                val normalPaint = Paint().apply {
                    isAntiAlias = true
                    textSize = 12f
                }

                val smallPaint = Paint().apply {
                    isAntiAlias = true
                    textSize = 10f
                }

                val smallBoldPaint = Paint().apply {
                    isAntiAlias = true
                    textSize = 10f
                    isFakeBoldText = true
                }

                val tinyPaint = Paint().apply {
                    isAntiAlias = true
                    textSize = 9f
                }

                val tinyBoldPaint = Paint().apply {
                    isAntiAlias = true
                    textSize = 9f
                    isFakeBoldText = true
                }

                // Cores de fundo para linhas alternadas
                val lightBlueBackgroundPaint = Paint().apply {
                    color = "#E6F3FF".toColorInt()
                    style = Paint.Style.FILL
                    isAntiAlias = true
                }

                val whiteBackgroundPaint = Paint().apply {
                    color = "#FFFFFF".toColorInt()
                    style = Paint.Style.FILL
                    isAntiAlias = true
                }

                var currentY = 50f

                // Função auxiliar para desenhar label + valor
                fun drawLabeledText(
                    canvas: android.graphics.Canvas,
                    label: String,
                    value: String,
                    x: Float,
                    y: Float,
                    fontSize: Float = 10f
                ) {
                    val labelPaint = if (fontSize == 9f) tinyBoldPaint else smallBoldPaint
                    val valuePaint = if (fontSize == 9f) tinyPaint else smallPaint

                    canvas.drawText("$label:", x, y, labelPaint)
                    val labelWidth = labelPaint.measureText("$label:") + 15f
                    canvas.drawText(value, x + labelWidth, y, valuePaint)
                }

                // Função para quebrar texto em múltiplas linhas
                fun wrapTextByWidth(
                    text: String,
                    maxWidth: Float,
                    paintToMeasure: Paint
                ): List<String> {
                    val lines = mutableListOf<String>()
                    val words = text.split(" ")
                    var currentLine = StringBuilder()

                    for (word in words) {
                        val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
                        if (paintToMeasure.measureText(testLine) <= maxWidth) {
                            currentLine.clear().append(testLine)
                        } else {
                            if (currentLine.isNotEmpty()) {
                                lines.add(currentLine.toString())
                            }
                            currentLine.clear().append(word)
                        }
                    }
                    if (currentLine.isNotEmpty()) {
                        lines.add(currentLine.toString())
                    }
                    return lines
                }

                // === CABEÇALHO ===
                // Título do sistema
                currentCanvas.drawText("LISTMIX - Sistema de Pedidos", leftMargin, currentY, headerPaint)
                currentY += 30f

                // Título do documento
                currentCanvas.drawText(
                    "PEDIDO #${orderData.orderId}",
                    leftMargin,
                    currentY,
                    titlePaint
                )
                currentY += 40f

                // === INFORMAÇÕES DO PEDIDO ===
                currentCanvas.drawText("INFORMAÇÕES DO PEDIDO", leftMargin, currentY, headerPaint)
                currentY += 25f

                drawLabeledText(currentCanvas, "Número", "${orderData.orderId}", leftMargin, currentY)
                currentY += lineHeight

                drawLabeledText(currentCanvas, "Data", orderData.createdDate, leftMargin, currentY)
                currentY += lineHeight

                drawLabeledText(currentCanvas, "Horário", orderData.createdTime, leftMargin, currentY)
                currentY += lineHeight

                drawLabeledText(
                    currentCanvas,
                    "Status",
                    if (orderData.isActive) "Ativo" else "Inativo",
                    leftMargin,
                    currentY
                )
                currentY += lineHeight

                drawLabeledText(
                    currentCanvas,
                    "Total de Produtos",
                    "${orderData.totalProducts}",
                    leftMargin,
                    currentY
                )
                currentY += lineHeight

                drawLabeledText(
                    currentCanvas,
                    "Total de Itens",
                    "${orderData.totalItems}",
                    leftMargin,
                    currentY
                )
                currentY += 30f

                // === TABELA DE ITENS ===
                currentCanvas.drawText("ITENS DO PEDIDO", leftMargin, currentY, headerPaint)
                currentY += lineHeight

                // Cabeçalho da tabela
                currentCanvas.drawText("PLU", leftMargin + 5f, currentY, tinyBoldPaint)
                currentCanvas.drawText("Produto", leftMargin + 70f, currentY, tinyBoldPaint)
                currentCanvas.drawText("Categoria", leftMargin + 250f, currentY, tinyBoldPaint)
                currentCanvas.drawText("Qtd.", leftMargin + 370f, currentY, tinyBoldPaint)
                currentCanvas.drawText("Tipo", leftMargin + 430f, currentY, tinyBoldPaint)
                currentY += lineHeight

                // Linha separadora
                val linePaint = Paint()
                currentCanvas.drawLine(leftMargin, currentY - 5f, rightMargin, currentY - 5f, linePaint)
                currentY += 5f

                // Itens do pedido
                var itemIndex = 0
                for (item in orderData.items) {
                    // Calcular altura do item
                    val productDescriptionMaxWidth = (leftMargin + 250f) - (leftMargin + 70f) - 5f
                    val productNameLines = wrapTextByWidth(
                        item.productName,
                        productDescriptionMaxWidth,
                        tinyPaint
                    )
                    val itemCalculatedHeight = maxOf(lineHeight, productNameLines.size * lineHeight * 0.9f)

                    // Verificar se precisa de nova página
                    if (currentY + itemCalculatedHeight + lineHeight * 2 > 750f) {
                        pdfDocument.finishPage(currentPage)
                        val newPageInfo = PdfDocument.PageInfo.Builder(
                            595,
                            842,
                            pdfDocument.pages.size + 1
                        ).create()
                        currentPage = pdfDocument.startPage(newPageInfo)
                        currentCanvas = currentPage.canvas
                        currentY = 50f

                        // Redesenhar cabeçalho da tabela
                        currentCanvas.drawText("PLU", leftMargin + 5f, currentY, tinyBoldPaint)
                        currentCanvas.drawText("Produto", leftMargin + 70f, currentY, tinyBoldPaint)
                        currentCanvas.drawText("Categoria", leftMargin + 250f, currentY, tinyBoldPaint)
                        currentCanvas.drawText("Qtd.", leftMargin + 370f, currentY, tinyBoldPaint)
                        currentCanvas.drawText("Tipo", leftMargin + 430f, currentY, tinyBoldPaint)
                        currentY += lineHeight
                        currentCanvas.drawLine(leftMargin, currentY - 5f, rightMargin, currentY - 5f, linePaint)
                        currentY += 5f
                    }

                    val itemStartY = currentY

                    // Fundo alternado
                    val backgroundPaint = if (itemIndex % 2 == 0) {
                        lightBlueBackgroundPaint
                    } else {
                        whiteBackgroundPaint
                    }

                    currentCanvas.drawRect(
                        leftMargin,
                        currentY - lineHeight + 2f,
                        rightMargin,
                        currentY + itemCalculatedHeight - 2f,
                        backgroundPaint
                    )

                    // Desenhar dados do item
                    currentCanvas.drawText(
                        item.productCode.toString(),
                        leftMargin + 5f,
                        itemStartY,
                        tinyPaint
                    )

                    // Nome do produto com quebra de linha
                    productNameLines.forEachIndexed { index, line ->
                        currentCanvas.drawText(
                            line,
                            leftMargin + 70f,
                            itemStartY + (index * lineHeight * 0.9f),
                            tinyPaint
                        )
                    }

                    currentCanvas.drawText(
                        item.category,
                        leftMargin + 250f,
                        itemStartY,
                        tinyPaint
                    )

                    currentCanvas.drawText(
                        item.quantity.toString(),
                        leftMargin + 370f,
                        itemStartY,
                        tinyPaint
                    )

                    currentCanvas.drawText(
                        item.weightType?.displayName ?: "-",
                        leftMargin + 430f,
                        itemStartY,
                        tinyPaint
                    )

                    currentY += itemCalculatedHeight + 5f

                    // Linha separadora entre itens
                    currentCanvas.drawLine(leftMargin, currentY, rightMargin, currentY, linePaint)
                    currentY += 10f

                    itemIndex++
                }

                currentY += 8f

                // === TOTAIS ===
                currentCanvas.drawLine(
                    leftMargin + 320f,
                    currentY - 5f,
                    rightMargin,
                    currentY - 5f,
                    linePaint
                )
                currentY += 5f

                currentCanvas.drawText(
                    "Total de Produtos:",
                    leftMargin + 320f,
                    currentY,
                    normalPaint
                )
                currentCanvas.drawText(
                    "${orderData.totalProducts}",
                    leftMargin + 460f,
                    currentY,
                    normalPaint
                )
                currentY += lineHeight

                currentCanvas.drawText(
                    "TOTAL DE ITENS:",
                    leftMargin + 320f,
                    currentY,
                    headerPaint
                )
                currentCanvas.drawText(
                    "${orderData.totalItems}",
                    leftMargin + 460f,
                    currentY,
                    headerPaint
                )

                pdfDocument.finishPage(currentPage)

                // === SALVAR ARQUIVO ===
                val fileName = "pedido_${orderData.orderId}.pdf"
                val downloadsDir = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS
                )
                val file = File(downloadsDir, fileName)

                try {
                    val fileOutputStream = FileOutputStream(file)
                    pdfDocument.writeTo(fileOutputStream)
                    fileOutputStream.close()
                    pdfDocument.close()

                    logger.i { "PDF salvo em: ${file.absolutePath}" }
                    Result.success(file.absolutePath)
                } catch (e: IOException) {
                    logger.e { "Erro ao salvar PDF: ${e.message}" }
                    Result.failure(e)
                }

            } catch (e: Exception) {
                logger.e { "Erro ao gerar PDF: ${e.message}" }
                Result.failure(e)
            }
        }

    /**
     * Abre o PDF gerado em um visualizador externo
     */
    private fun openPDF(filePath: String) {
        try {
            val file = File(filePath)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
            }

            context.startActivity(intent)
        } catch (e: Exception) {
            logger.e { "Erro ao abrir PDF: ${e.message}" }
            // Fallback: abrir pasta de downloads
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(
                    Uri.parse("content://com.android.externalstorage.documents/"),
                    "*/*"
                )
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        }
    }
}

/**
 * Implementação Android da função para criar PDFGenerator
 */
actual fun createPDFGenerator(): PDFGenerator {
    return PDFGenerator()
}