package pharmacare.util

import com.lowagie.text.*
import com.lowagie.text.pdf.*
import pharmacare.model.{CartItem, Order, OrderItem, User}
import java.io.{File, FileOutputStream}
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Utility object responsible for generating PDF receipts.
 * Uses the OpenPDF library (com.lowagie) to construct formatted documents containing
 * transaction details, itemized lists, and total calculations.
 */
object ReceiptGenerator:

  private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

  /**
   * Generates a new receipt for an immediate checkout transaction.
   * Converts current Cart items into a PDF document.
   *
   * @param targetFile The file location where the PDF will be saved.
   * @param orderId The unique identifier for the new order.
   * @param user The user performing the transaction.
   * @param items The list of items currently in the cart.
   * @param total The total cost of the transaction.
   * @param paymentMethod The selected payment method.
   */
  def saveTo(targetFile: File, orderId: Int, user: User, items: Seq[CartItem], total: Double, paymentMethod: String): Unit =
    val nowStr = LocalDateTime.now().format(formatter)

    generatePdf(
      targetFile,
      orderId,
      user.username.value,
      total,
      paymentMethod,
      nowStr,
      isReprint = false,
      items.map(i => (i.medication.name.value, i.quantity.value, i.total))
    )

  /**
   * Regenerates a receipt for a historical order.
   * Retrieves data from the Order model and formats it as a "Reprinted Copy".
   *
   * @param targetFile The file location where the PDF will be saved.
   * @param order The historical order object.
   * @param items The list of items associated with that historical order.
   * @param user The user requesting the receipt.
   */
  def saveHistoryTo(targetFile: File, order: Order, items: Seq[OrderItem], user: User): Unit =
    generatePdf(
      targetFile,
      order.id,
      user.username.value,
      order.totalAmount,
      order.paymentMethod,
      order.orderDate,
      isReprint = true,
      items.map(i => (i.medName, i.quantity, i.price * i.quantity))
    )

  /**
   * Core internal method for PDF construction.
   * Orchestrates the document creation process, including header setup, table generation,
   * and footer formatting.
   *
   * @param targetFile The output file.
   * @param orderId Order ID to display.
   * @param username Username to display.
   * @param total Grand total amount.
   * @param paymentMethod Payment method used.
   * @param orderDate Date string of the transaction.
   * @param isReprint Flag to indicate if this is a historical reprint.
   * @param rows Sequence of tuples containing (Item Name, Quantity, Total Price) for the table.
   */
  private def generatePdf(
                           targetFile: File,
                           orderId: Int,
                           username: String,
                           total: Double,
                           paymentMethod: String,
                           orderDate: String,
                           isReprint: Boolean,
                           rows: Seq[(String, Int, Double)]
                         ): Unit =

    val document = new Document()

    try
      PdfWriter.getInstance(document, new FileOutputStream(targetFile))
      document.open()

      // 1. Header Section
      val titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22)
      val title = new Paragraph("PharmaCare Receipt", titleFont)
      title.setAlignment(Element.ALIGN_CENTER)
      document.add(title)
      document.add(new Paragraph("\n"))

      // 2. Metadata Section
      document.add(new Paragraph(s"Order ID:       #$orderId"))
      document.add(new Paragraph(s"Order Date:     $orderDate"))
      document.add(new Paragraph(s"Customer:       $username"))
      document.add(new Paragraph(s"Payment Method: $paymentMethod"))
      document.add(new Paragraph("\n"))

      // 3. Table Section
      val table = new PdfPTable(3)
      table.setWidthPercentage(100)
      table.setWidths(Array(4f, 1f, 2f)) // Relative column widths

      // Table Headers
      addCell(table, "Item Description", bold = true)
      addCell(table, "Qty", bold = true)
      addCell(table, "Price (RM)", bold = true)

      // Populate Table Rows
      rows.foreach:
        case (name, qty, itemTotal) =>
          addCell(table, name)
          addCell(table, qty.toString)
          addCell(table, FormatUtil.formatPrice(itemTotal))

      document.add(table)

      // 4. Totals Section
      document.add(new Paragraph("\n"))
      val totalFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)
      val totalPara = new Paragraph(s"Grand Total: ${FormatUtil.formatPrice(total)}", totalFont)
      totalPara.setAlignment(Element.ALIGN_RIGHT)
      document.add(totalPara)

      // 5. Footer Section
      document.add(new Paragraph("\n\n\n"))

      // Conditional footer text based on reprint status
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
      // Ensure document is always closed to flush streams and release file locks
      document.close()

  /**
   * Helper method to add a formatted cell to the PDF table.
   */
  private def addCell(table: PdfPTable, text: String, bold: Boolean = false): Unit =
    val font = if bold then
      FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)
    else
      FontFactory.getFont(FontFactory.HELVETICA, 12)

    val cell = new PdfPCell(new Phrase(text, font))
    cell.setPadding(6)
    table.addCell(cell)

end ReceiptGenerator