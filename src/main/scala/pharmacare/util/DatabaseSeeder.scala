package pharmacare.util

import pharmacare.model.{Medication, Admin, Customer}
import pharmacare.dao.{MedicationDAO, UserDAO}
import scalikejdbc.*
import scala.util.Random

/**
 * Utility object responsible for initializing the database with sample data.
 *
 * CRITICAL: This class serves as the source of truth for testing data.
 * The data pools defined here (Brands, Categories, Forms) are strictly synchronized
 * with the Dropdown/ComboBox options in the `MedicationEditDialogController`.
 * This ensures that any randomly generated product can be successfully opened and edited
 * in the UI without causing validation errors or blank fields.
 */
object DatabaseSeeder:

  // ==============================================================================
  // DATA POOLS (Synchronized with UI Components)
  // ==============================================================================

  // Represents the valid options available in the 'Brand' ComboBox.
  // Using unauthorized brands here would cause the Edit Dialog to show an empty selection.
  private val brands = Seq("PharmaCare", "Pfizer", "GSK", "Bayer", "Novartis", "Roche", "Johnson & Johnson", "Panadol")

  // Generic product names used to construct realistic medication titles (e.g., "Pfizer Vitamin C").
  private val products = Seq("Paracetamol", "Cough Syrup", "Vitamin C", "Multivitamins", "Antiseptic Cream", "Nasal Spray", "Pain Relief", "Eye Drops", "Inhaler")

  // Variants to add diversity to product names.
  private val variants = Seq("Extra Strength", "Fast Acting", "Kids", "Night", "Non-Drowsy", "Daily", "Max")

  // Represents the valid options available in the 'Category' ComboBox.
  private val categories = Seq("Pain Relief", "Antibiotics", "Supplements", "First Aid", "Allergy", "Cold & Flu", "Digestive Health")

  // Represents the valid options available in the 'Form' ComboBox.
  private val forms = Seq("Tablet", "Capsule", "Liquid", "Cream", "Injection", "Drop", "Inhaler")

  // Represents the valid options available in the 'Symptoms' Multi-Select MenuButton.
  private val symptomPool = Seq("Fever", "Headache", "Cough", "Flu", "Sore Throat", "Fatigue", "Nausea", "Dizziness", "Pain", "Rash")

  private val defaultImage = "default.png"

  /**
   * Orchestrates the entire database seeding workflow.
   * Calls specific seeders for Users, Inventory, and Sales History.
   *
   * @param count The target number of medications to generate (default is 50).
   */
  def seed(count: Int = 50): Unit =
    seedUsers()
    seedMedications(count)
    seedHistoryOrders()

  /**
   * Initializes default user accounts for system access.
   * Creates an 'admin' (for product management/reports) and a 'user' (for shopping/checkout)
   * if they do not already exist in the database.
   */
  private def seedUsers(): Unit =
    if UserDAO.find("admin").isEmpty then
      UserDAO.save(new Admin("admin", "admin123"))
      println("INFO: Default Admin account created.")

    if UserDAO.find("user").isEmpty then
      UserDAO.save(new Customer("user", "user123", "No.123 Jalan ABC", "Selangor", 25, "Female"))
      println("INFO: Default Customer account created.")

  /**
   * Populates the medication inventory with a mix of "Smart" and "Random" data.
   *
   * Strategy:
   * 1. Smart Data: Inserts a few hardcoded, real-world examples (e.g., Panadol Actifast) for demo purposes.
   * 2. Random Data: Generates the remaining items using the synchronized data pools above.
   * This ensures specific volume requirements are met for testing pagination.
   *
   * @param count Total number of items to populate.
   */
  private def seedMedications(count: Int): Unit =
    // Idempotency check: Prevent duplicate data generation if the database is already populated.
    if MedicationDAO.getAll().nonEmpty then
      println("WARN: Medication data already exists. Skipping inventory seed.")
    else
      println(s"INFO: Seeding medications (Smart + Random Generation, Target: $count)...")

      // 1. Insert Deterministic Data (Real-world examples)
      val smartData = Seq(
        new Medication("Panadol Actifast", "Panadol", "Tablet", "Pain Relief", "Headache, Fever, Pain", "Absorbed twice as fast. Effective for headache and fever relief.", 15.50, 50, "panadol.png"),
        new Medication("Vitamin C 500mg", "Bayer", "Tablet", "Supplements", "Fatigue, Flu", "Supports immune system health. Reduces cold duration.", 35.00, 100, "default.png"),
        new Medication("Cough Relief Syrup", "PharmaCare", "Liquid", "Cold & Flu", "Cough, Sore Throat", "Herbal formula for cough and sore throat relief.", 12.00, 20, "default.png"),
        new Medication("Antiseptic Cream", "Dettol", "Cream", "First Aid", "Rash, Pain", "Antiseptic cream for cuts and scratches.", 10.50, 30, "default.png")
      )

      smartData.foreach(MedicationDAO.save)

      // 2. Insert Stochastic Data (Randomized but Valid)
      val random = new Random()
      val remainingCount = count - smartData.length

      if remainingCount > 0 then
        for i <- 1 to remainingCount do
          // Select random attributes from the valid pools to ensure UI compatibility
          val brand = brands(random.nextInt(brands.length))
          val product = products(random.nextInt(products.length))
          val variant = variants(random.nextInt(variants.length))
          val category = categories(random.nextInt(categories.length))
          val form = forms(random.nextInt(forms.length))

          // Generate 1 to 3 random symptoms and format them as a comma-separated string
          // This format is required by the Multi-Select MenuButton in the Edit Dialog
          val numSymptoms = random.nextInt(3) + 1
          val selectedSymptoms = random.shuffle(symptomPool).take(numSymptoms).mkString(", ")

          val fullName = s"$brand $product - $variant"
          val description = s"High quality $category product from $brand. Formulated as $form. Suitable for treating $selectedSymptoms."

          // Generate a realistic price (e.g., 10.50 to 150.99) with 2 decimal precision
          val price = 10.0 + (random.nextInt(140) + random.nextDouble())
          val finalPrice = BigDecimal(price).setScale(2, BigDecimal.RoundingMode.HALF_UP).toDouble
          val stock = random.nextInt(100) + 1

          val med = new Medication(fullName, brand, form, category, selectedSymptoms, description, finalPrice, stock, defaultImage)
          MedicationDAO.save(med)

  /**
   * Generates mock historical sales data for the 'Sales Report' dashboard.
   * Creates orders spread across 2024 and 2025 to visualize trends on the bar chart.
   *
   * Logic:
   * - Randomly assigns orders to 'admin' or 'user'.
   * - Randomizes timestamps, order quantities, and items purchased.
   */
  private def seedHistoryOrders(): Unit =
    val orderCount = DB readOnly { implicit session =>
      sql"select count(*) from app_order".map(_.long(1)).single.apply().getOrElse(0L)
    }

    if orderCount > 10 then
      println("WARN: Historical orders already exist. Skipping history seed.")
    else
      println("INFO: Seeding historical orders for 2024 & 2025...")

      val allMeds = MedicationDAO.getAll()
      if allMeds.nonEmpty then

        val random = new Random()
        val users = Seq("user", "admin")
        val years = Seq(2024, 2025)

        // Use a local transaction to ensure all order data is committed atomically
        DB localTx { implicit session =>
          for year <- years do
            // Generate between 30 and 50 orders per year to create visible data variance
            val ordersPerYear = 30 + random.nextInt(20)

            for _ <- 1 to ordersPerYear do
              // Generate a random timestamp within the year
              val month = random.nextInt(12) + 1
              val day = random.nextInt(28) + 1
              val hour = random.nextInt(24)
              val minute = random.nextInt(60)
              val dateStr = f"$year-$month%02d-$day%02d $hour%02d:$minute%02d:00"

              // Randomly build a shopping cart with 1-4 distinct items
              val itemsCount = random.nextInt(4) + 1
              val orderItems = (1 to itemsCount).map { _ =>
                val med = allMeds(random.nextInt(allMeds.length))
                val qty = random.nextInt(3) + 1
                (med, qty)
              }

              // Calculate total amount
              val totalAmount = orderItems.map { case (m, q) => m.price.value * q }.sum
              val user = users(random.nextInt(users.length))

              // 1. Insert the main Order record
              val orderId = sql"""
                INSERT INTO app_order (username, order_date, total_amount, status, payment_method)
                VALUES ($user, $dateStr, $totalAmount, 'Completed', 'Credit Card')
              """.updateAndReturnGeneratedKey.apply().toInt

              // 2. Insert the associated Line Items (Order Details)
              orderItems.foreach { case (med, qty) =>
                sql"""
                  INSERT INTO order_item (order_id, med_name, quantity, price)
                  VALUES ($orderId, ${med.name.value}, $qty, ${med.price.value})
                """.update.apply()
              }
        }
        println("SUCCESS: Historical orders seeded!")

end DatabaseSeeder