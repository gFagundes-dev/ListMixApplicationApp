package br.com.listmix.listmixapplicationapp.core.pdf

import br.com.listmix.listmixapplicationapp.order.pdf.data.OrderPDFData
import co.touchlab.kermit.Logger
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.useContents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.CoreFoundation.CFStringCreateWithCString
import platform.CoreFoundation.CFURLCreateWithFileSystemPath
import platform.CoreFoundation.kCFStringEncodingUTF8
import platform.CoreFoundation.kCFURLPOSIXPathStyle
import platform.CoreGraphics.CGContextAddLineToPoint
import platform.CoreGraphics.CGContextBeginPage
import platform.CoreGraphics.CGContextEndPage
import platform.CoreGraphics.CGContextFillRect
import platform.CoreGraphics.CGContextMoveToPoint
import platform.CoreGraphics.CGContextRelease
import platform.CoreGraphics.CGContextSelectFont
import platform.CoreGraphics.CGContextSetRGBFillColor
import platform.CoreGraphics.CGContextSetTextDrawingMode
import platform.CoreGraphics.CGContextShowTextAtPoint
import platform.CoreGraphics.CGContextStrokePath
import platform.CoreGraphics.CGPDFContextCreateWithURL
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGTextDrawingMode
import platform.CoreGraphics.CGTextEncoding
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication

/**
 * Implementação iOS da geração de PDF para pedidos
 */
actual class PDFGenerator {
    private val logger = Logger.withTag("PDFGenerator")

    actual suspend fun generateAndShowOrderPDF(orderData: OrderPDFData): Result<String> =
        withContext(Dispatchers.Main) {
            try {
                val filePath = generateOrderPDF(orderData).getOrThrow()

                // Compartilhar o arquivo PDF no iOS
                shareFile(filePath)

                Result.success("PDF gerado e compartilhado com sucesso")
            } catch (e: Exception) {
                logger.e { "Erro ao gerar e mostrar PDF: ${e.message}" }
                Result.failure(e)
            }
        }

    @OptIn(ExperimentalForeignApi::class)
    actual suspend fun generateOrderPDF(orderData: OrderPDFData): Result<String> =
        withContext(Dispatchers.Default) {
            try {
                logger.i { "Iniciando geração de PDF para pedido ${orderData.orderId}" }

                // Configurações da página A4 em pontos (72 DPI)
                val pageRect = CGRectMake(0.0, 0.0, 595.0, 842.0) // A4: 8.27 x 11.69 inches
                val leftMargin = 50.0
                val rightMargin = 545.0
                val lineHeight = 20.0

                // Criar arquivo PDF
                val fileName = "pedido_${orderData.orderId}.pdf"
                val documentsPath = NSSearchPathForDirectoriesInDomains(
                    NSDocumentDirectory,
                    NSUserDomainMask,
                    true
                ).first() as String
                val filePath = "$documentsPath/$fileName"

                // Criar contexto PDF - converter para CFURLRef
                val cfURL = CFURLCreateWithFileSystemPath(
                    null,
                    CFStringCreateWithCString(null, filePath, kCFStringEncodingUTF8),
                    kCFURLPOSIXPathStyle,
                    false
                )
                val pdfContext = memScoped {
                    CGPDFContextCreateWithURL(cfURL, pageRect.ptr, null)
                } ?: return@withContext Result.failure(Exception("Falha ao criar contexto PDF"))

                // Iniciar primeira página
                memScoped { CGContextBeginPage(pdfContext, pageRect.ptr) }

                var currentY = 50.0

                // Configurações de texto
                CGContextSelectFont(pdfContext, "Helvetica", 12.0, CGTextEncoding.kCGEncodingMacRoman)
                CGContextSetTextDrawingMode(pdfContext, CGTextDrawingMode.kCGTextFill)
                CGContextSetRGBFillColor(pdfContext, 0.0, 0.0, 0.0, 1.0)

                // Função para normalizar texto removendo acentos
                fun normalizeText(text: String): String {
                    return text
                        .replace("á", "a").replace("Á", "A")
                        .replace("é", "e").replace("É", "E")
                        .replace("í", "i").replace("Í", "I")
                        .replace("ó", "o").replace("Ó", "O")
                        .replace("ú", "u").replace("Ú", "U")
                        .replace("à", "a").replace("À", "A")
                        .replace("â", "a").replace("Â", "A")
                        .replace("ê", "e").replace("Ê", "E")
                        .replace("ô", "o").replace("Ô", "O")
                        .replace("ã", "a").replace("Ã", "A")
                        .replace("õ", "o").replace("Õ", "O")
                        .replace("ç", "c").replace("Ç", "C")
                        .replace("ü", "u").replace("Ü", "U")
                        .replace(""", "\"").replace(""", "\"")
                        .replace("'", "'").replace("'", "'")
                        .replace("–", "-").replace("—", "-")
                        .replace("º", "o").replace("ª", "a")
                }

                // Função para desenhar retângulo de fundo
                fun drawBackgroundRect(x: Double, y: Double, width: Double, height: Double, isLightBlue: Boolean) {
                    if (isLightBlue) {
                        // Azul claro: #E6F3FF
                        CGContextSetRGBFillColor(pdfContext, 230.0/255.0, 243.0/255.0, 255.0/255.0, 1.0)
                    } else {
                        // Branco
                        CGContextSetRGBFillColor(pdfContext, 1.0, 1.0, 1.0, 1.0)
                    }

                    val rect = CGRectMake(x, 842.0 - y - height, width, height)
                    CGContextFillRect(pdfContext, rect)

                    // Restaurar cor do texto para preto
                    CGContextSetRGBFillColor(pdfContext, 0.0, 0.0, 0.0, 1.0)
                }

                // Função para desenhar texto
                fun drawText(text: String, x: Double, y: Double, fontSize: Double = 12.0, bold: Boolean = false) {
                    val normalizedText = normalizeText(text)
                    val fontName = if (bold) "Helvetica-Bold" else "Helvetica"
                    CGContextSelectFont(pdfContext, fontName, fontSize, CGTextEncoding.kCGEncodingMacRoman)
                    CGContextShowTextAtPoint(pdfContext, x, 842.0 - y, normalizedText, normalizedText.length.convert())
                }

                // Função para desenhar linha
                fun drawLine(x1: Double, y1: Double, x2: Double, y2: Double) {
                    CGContextMoveToPoint(pdfContext, x1, 842.0 - y1)
                    CGContextAddLineToPoint(pdfContext, x2, 842.0 - y2)
                    CGContextStrokePath(pdfContext)
                }

                // Função para desenhar label + valor
                fun drawLabeledText(label: String, value: String, x: Double, y: Double, fontSize: Double = 10.0) {
                    drawText("$label:", x, y, fontSize, true)
                    val labelWidth = label.length * (fontSize * 0.6) + 15.0
                    drawText(value, x + labelWidth, y, fontSize, false)
                }

                // Função para quebrar texto em múltiplas linhas
                fun wrapText(text: String, maxChars: Int): List<String> {
                    val words = text.split(" ")
                    val lines = mutableListOf<String>()
                    var currentLine = ""

                    for (word in words) {
                        val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
                        if (testLine.length <= maxChars) {
                            currentLine = testLine
                        } else {
                            if (currentLine.isNotEmpty()) {
                                lines.add(currentLine)
                            }
                            currentLine = word
                        }
                    }

                    if (currentLine.isNotEmpty()) {
                        lines.add(currentLine)
                    }

                    return lines.ifEmpty { listOf(text) }
                }

                // === CABEÇALHO ===
                drawText("LISTMIX - Sistema de Pedidos", leftMargin, currentY, 14.0, true)
                currentY += 30.0

                drawText("PEDIDO #${orderData.orderId}", leftMargin, currentY, 18.0, true)
                currentY += 40.0

                // === INFORMAÇÕES DO PEDIDO ===
                drawText("INFORMACOES DO PEDIDO", leftMargin, currentY, 14.0, true)
                currentY += 25.0

                drawLabeledText("Numero", "${orderData.orderId}", leftMargin, currentY)
                currentY += lineHeight

                drawLabeledText("Data", orderData.createdDate, leftMargin, currentY)
                currentY += lineHeight

                drawLabeledText("Horario", orderData.createdTime, leftMargin, currentY)
                currentY += lineHeight

                drawLabeledText(
                    "Status",
                    if (orderData.isActive) "Ativo" else "Inativo",
                    leftMargin,
                    currentY
                )
                currentY += lineHeight

                drawLabeledText("Total de Produtos", "${orderData.totalProducts}", leftMargin, currentY)
                currentY += lineHeight

                drawLabeledText("Total de Itens", "${orderData.totalItems}", leftMargin, currentY)
                currentY += 30.0

                // === TABELA DE ITENS ===
                drawText("ITENS DO PEDIDO", leftMargin, currentY, 14.0, true)
                currentY += lineHeight

                // Cabeçalho da tabela
                drawText("PLU", leftMargin + 5.0, currentY, 9.0, true)
                drawText("Produto", leftMargin + 70.0, currentY, 9.0, true)
                drawText("Categoria", leftMargin + 250.0, currentY, 9.0, true)
                drawText("Qtd.", leftMargin + 370.0, currentY, 9.0, true)
                drawText("Tipo", leftMargin + 430.0, currentY, 9.0, true)
                currentY += lineHeight

                // Linha separadora
                drawLine(leftMargin, currentY - 5.0, rightMargin, currentY - 5.0)
                currentY += 5.0

                // Itens do pedido
                var itemIndex = 0
                for (item in orderData.items) {
                    // Quebrar nome do produto em múltiplas linhas
                    val productNameLines = wrapText(item.productName, 25)
                    val itemHeight = maxOf(1, productNameLines.size) * lineHeight * 0.9

                    // Verificar se precisa de nova página
                    if (currentY + itemHeight + lineHeight * 2 > 750.0) {
                        CGContextEndPage(pdfContext)
                        memScoped { CGContextBeginPage(pdfContext, pageRect.ptr) }
                        currentY = 50.0

                        // Redesenhar cabeçalho da tabela
                        drawText("PLU", leftMargin + 5.0, currentY, 9.0, true)
                        drawText("Produto", leftMargin + 70.0, currentY, 9.0, true)
                        drawText("Categoria", leftMargin + 250.0, currentY, 9.0, true)
                        drawText("Qtd.", leftMargin + 370.0, currentY, 9.0, true)
                        drawText("Tipo", leftMargin + 430.0, currentY, 9.0, true)
                        currentY += lineHeight
                        drawLine(leftMargin, currentY - 5.0, rightMargin, currentY - 5.0)
                        currentY += 5.0
                    }

                    val itemStartY = currentY

                    // Fundo alternado
                    val isLightBlue = itemIndex % 2 == 0
                    drawBackgroundRect(
                        leftMargin,
                        currentY - lineHeight + 2.0,
                        rightMargin - leftMargin,
                        itemHeight - 2.0,
                        isLightBlue
                    )

                    // Desenhar dados do item
                    drawText(item.productCode.toString(), leftMargin + 5.0, itemStartY, 9.0)

                    // Nome do produto com quebra de linha
                    productNameLines.forEachIndexed { index, line ->
                        drawText(
                            line,
                            leftMargin + 70.0,
                            itemStartY + (index * lineHeight * 0.9),
                            9.0
                        )
                    }

                    drawText(item.category, leftMargin + 250.0, itemStartY, 9.0)
                    drawText(item.quantity.toString(), leftMargin + 370.0, itemStartY, 9.0)
                    drawText(
                        item.weightType?.displayName ?: "-",
                        leftMargin + 430.0,
                        itemStartY,
                        9.0
                    )

                    currentY += itemHeight + 5.0

                    // Linha separadora entre itens
                    drawLine(leftMargin, currentY, rightMargin, currentY)
                    currentY += 10.0

                    itemIndex++
                }

                currentY += 8.0

                // === TOTAIS ===
                drawLine(leftMargin + 320.0, currentY - 5.0, rightMargin, currentY - 5.0)
                currentY += 5.0

                drawText("Total de Produtos:", leftMargin + 320.0, currentY, 12.0, false)
                drawText("${orderData.totalProducts}", leftMargin + 460.0, currentY, 12.0, false)
                currentY += lineHeight

                drawText("TOTAL DE ITENS:", leftMargin + 320.0, currentY, 14.0, true)
                drawText("${orderData.totalItems}", leftMargin + 460.0, currentY, 14.0, true)

                // Finalizar página e documento
                CGContextEndPage(pdfContext)
                CGContextRelease(pdfContext)

                logger.i { "PDF salvo em: $filePath" }
                Result.success(filePath)

            } catch (e: Exception) {
                logger.e { "Erro ao gerar PDF: ${e.message}" }
                Result.failure(e)
            }
        }

    @OptIn(ExperimentalForeignApi::class)
    private fun shareFile(filePath: String) {
        try {
            val fileURL = NSURL.fileURLWithPath(filePath)
            val activityViewController = UIActivityViewController(
                activityItems = listOf(fileURL),
                applicationActivities = null
            )

            val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController
            rootViewController?.presentViewController(
                activityViewController,
                animated = true,
                completion = null
            )
        } catch (e: Exception) {
            logger.e { "Erro ao compartilhar PDF: ${e.message}" }
        }
    }
}

/**
 * Implementação iOS da função para criar PDFGenerator
 */
actual fun createPDFGenerator(): PDFGenerator {
    return PDFGenerator()
}