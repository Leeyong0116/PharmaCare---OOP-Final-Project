package pharmacare.util

import com.lowagie.text._
import com.lowagie.text.pdf._
import pharmacare.model.{CartItem, Order, OrderItem, User} // ✅ 引入 Order 和 OrderItem
import java.io.{File, FileOutputStream}
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object ReceiptGenerator {

    // cart receipt
  def saveTo(targetFile: File, orderId: Int, user: User, items: Seq[CartItem], total: Double, paymentMethod: String): Unit = {
    generatePdf(targetFile, orderId, user.username, total, paymentMethod, items.map(i =>
      (i.medication.name.value, i.quantity.value, i.total)
    ))
  }

    // history receipt
  def saveHistoryTo(targetFile: File, order: Order, items: Seq[OrderItem], user: User): Unit = {
    generatePdf(targetFile, order.id, user.username, order.totalAmount, order.paymentMethod, items.map(i =>
      (i.medName, i.quantity, i.price * i.quantity)
    ))
  }

    // core logic
  private def generatePdf(targetFile: File, orderId: Int, username: String, total: Double, paymentMethod: String,
                          rows: Seq[(String, Int, Double)]): Unit = {

    val document = new Document()

    try {
      PdfWriter.getInstance(document, new FileOutputStream(targetFile))
      document.open()

      // title
      val titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22)
      val title = new Paragraph("PharmaCare Receipt", titleFont)
      title.setAlignment(Element.ALIGN_CENTER)
      document.add(title)
      document.add(new Paragraph("\n"))

      // product info
      val time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
      document.add(new Paragraph(s"Order ID:       #$orderId"))
      document.add(new Paragraph(s"Date:           $time")) // 注意: 这里打印的是下载时间，如果想打印下单时间，需传 orderDate
      document.add(new Paragraph(s"Customer:       $username"))
      document.add(new Paragraph(s"Payment Method: $paymentMethod"))
      document.add(new Paragraph("\n"))

      // table
      val table = new PdfPTable(3)
      table.setWidthPercentage(100)
      table.setWidths(Array(4f, 1f, 2f))

      addCell(table, "Item Description", bold = true)
      addCell(table, "Qty", bold = true)
      addCell(table, "Price (RM)", bold = true)


      rows.foreach { case (name, qty, itemTotal) =>
        addCell(table, name)
        addCell(table, qty.toString)
        addCell(table, FormatUtil.formatPrice(itemTotal))
      }

      document.add(table)


      document.add(new Paragraph("\n"))
      val totalFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)
      val totalPara = new Paragraph(s"Grand Total: ${FormatUtil.formatPrice(total)}", totalFont)
      totalPara.setAlignment(Element.ALIGN_RIGHT)
      document.add(totalPara)

      // footer
      document.add(new Paragraph("\n\n\n"))
      val footer = new Paragraph("Thank you for shopping with PharmaCare!\n(Reprinted Copy)", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10))
      footer.setAlignment(Element.ALIGN_CENTER)
      document.add(footer)

    } catch {
      case e: Exception => e.printStackTrace()
    } finally {
      document.close()
    }
  }

  private def addCell(table: PdfPTable, text: String, bold: Boolean = false): Unit = {
    val font = if (bold) FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)
    else FontFactory.getFont(FontFactory.HELVETICA, 12)
    val cell = new PdfPCell(new Phrase(text, font))
    cell.setPadding(6)
    table.addCell(cell)
  }
}