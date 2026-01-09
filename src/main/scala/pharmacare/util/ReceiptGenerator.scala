package pharmacare.util

import com.lowagie.text.*
import com.lowagie.text.pdf.*
import pharmacare.model.{CartItem, Order, OrderItem, User}
import java.io.{File, FileOutputStream}
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object ReceiptGenerator:

  private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

  def saveTo(targetFile: File, orderId: Int, user: User, items: Seq[CartItem], total: Double, paymentMethod: String): Unit =
    val nowStr = LocalDateTime.now().format(formatter)

    generatePdf(
      targetFile,
      orderId,
      user.username.value, 
      total,
      paymentMethod,
      nowStr,
      false,
      items.map(i => (i.medication.name.value, i.quantity.value, i.total))
    )


  def saveHistoryTo(targetFile: File, order: Order, items: Seq[OrderItem], user: User): Unit =
    generatePdf(
      targetFile,
      order.id,
      user.username.value, 
      order.totalAmount,
      order.paymentMethod,
      order.orderDate,
      true,
      items.map(i => (i.medName, i.quantity, i.price * i.quantity))
    )


  private def generatePdf(targetFile: File,
                          orderId: Int,
                          username: String,
                          total: Double,
                          paymentMethod: String,
                          orderDate: String,
                          isReprint: Boolean,
                          rows: Seq[(String, Int, Double)]): Unit =

    val document = new Document()

    try
      PdfWriter.getInstance(document, new FileOutputStream(targetFile))
      document.open()


      val titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22)
      val title = new Paragraph("PharmaCare Receipt", titleFont)
      title.setAlignment(Element.ALIGN_CENTER)
      document.add(title)
      document.add(new Paragraph("\n"))


      document.add(new Paragraph(s"Order ID:       #$orderId"))
      document.add(new Paragraph(s"Order Date:     $orderDate"))
      document.add(new Paragraph(s"Customer:       $username"))
      document.add(new Paragraph(s"Payment Method: $paymentMethod"))
      document.add(new Paragraph("\n"))


      val table = new PdfPTable(3)
      table.setWidthPercentage(100)
      table.setWidths(Array(4f, 1f, 2f))

      addCell(table, "Item Description", bold = true)
      addCell(table, "Qty", bold = true)
      addCell(table, "Price (RM)", bold = true)

      rows.foreach:
        case (name, qty, itemTotal) =>
          addCell(table, name)
          addCell(table, qty.toString)
          addCell(table, FormatUtil.formatPrice(itemTotal))

      document.add(table)

      document.add(new Paragraph("\n"))
      val totalFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)
      val totalPara = new Paragraph(s"Grand Total: ${FormatUtil.formatPrice(total)}", totalFont)
      totalPara.setAlignment(Element.ALIGN_RIGHT)
      document.add(totalPara)

      // footer
      document.add(new Paragraph("\n\n\n"))

      // show "Reprinted Copy" if it's a reprinted receipt
      val footerText = if isReprint then
        "Thank you for shopping with PharmaCare!\n(Reprinted Copy)"
      else
        "Thank you for shopping with PharmaCare!"

      val footer = new Paragraph(footerText, FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10))
      footer.setAlignment(Element.ALIGN_CENTER)
      document.add(footer)

    catch
      case e: Exception => e.printStackTrace()
    finally
      document.close()

  private def addCell(table: PdfPTable, text: String, bold: Boolean = false): Unit =
    val font = if bold then
      FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)
    else
      FontFactory.getFont(FontFactory.HELVETICA, 12)

    val cell = new PdfPCell(new Phrase(text, font))
    cell.setPadding(6)
    table.addCell(cell)

end ReceiptGenerator