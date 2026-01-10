package pharmacare.util

import pharmacare.model.{Medication, Admin, Customer}
import pharmacare.dao.{MedicationDAO, UserDAO}
import scalikejdbc.*
import scala.util.Random

/**
 * Utility object responsible for populating the database with initial and mock data.
 * This class ensures that the application has a baseline state for testing and demonstration
 * purposes, including user accounts, product inventory, and historical transaction records.
 */
object DatabaseSeeder:

  // === Data Pools for Randomized Generation ===
  // These collections serve as the source vocabulary for generating synthetic product data.
  private val brands = Seq("Panadol", "Nurofen", "Strepsils", "Vicks", "Blackmores", "Swisse", "Dettol", "Eucerin", "Colgate", "HURIX'S", "Neutrovis", "Bayer", "Pfizer", "GSK")
  private val products = Seq("Paracetamol", "Cough Syrup", "Vitamin C", "Fish Oil", "Lozenges", "Nasal Spray", "Pain Relief", "Cream", "Face Wash", "Sanitizer", "Bandages", "Eye Drops")
  private val variants = Seq("Extra Strength", "Fast Acting", "Kids", "Night", "Non-Drowsy", "Lemon", "Menthol", "500mg", "Herbal", "Original")
  private val categories = Seq("Pain Relief", "Supplements", "First Aid", "Skincare", "General Health", "Cold & Flu")
  private val forms = Seq("Tablet", "Capsule", "Liquid", "Syrup", "Cream", "Gel", "Spray", "Equipment")

  private val symptomPool = Seq("Headache", "Fever", "Cough", "Flu", "Sore Throat", "Muscle Pain", "Back Pain", "Itchy Skin", "Rash", "Fatigue", "Runny Nose", "Indigestion", "Cut", "Weak Immunity")

  private val defaultImage = "default.png"

  /**
   * Orchestrates the database seeding process.
   *
   * @param count The target number of total medications to ensure in the database.
   */
  def seed(count: Int = 50): Unit =
    seedUsers()
    seedMedications(count)
    seedHistoryOrders()

  /**
   * Initializes default user accounts if they do not exist.
   * Ensures an 'admin' and a standard 'user' are available for immediate system access.
   */
  private def seedUsers(): Unit =
    if UserDAO.find("admin").isEmpty then
      UserDAO.save(new Admin("admin", "admin123"))
      println("INFO: Admin account seeded.")

    if UserDAO.find("user").isEmpty then
      UserDAO.save(new Customer("user", "user123", "No.123 Jalan ABC", "Selangor", 25, "Female"))
      println("INFO: Customer account seeded.")

  /**
   * Populates the medication inventory.
   * Uses a hybrid approach:
   * 1. Deterministic Seeding: Inserts specific, real-world examples (Smart Data).
   * 2. Stochastic Seeding: Generates randomized products to reach the requested 'count'.
   */
  private def seedMedications(count: Int): Unit =
    // Idempotency check: Do not re-seed if data exists
    if MedicationDAO.getAll().nonEmpty then
      println("WARN: Medication data exists. Skipping medication seed.")
    else
      println(s"INFO: Seeding medications (Smart + Random, Total: $count)...")

      // 1. Insert Deterministic Data
      val smartData = Seq(
        new Medication("Panadol Actifast", "GSK", "Tablet", "Painkiller", "Headache, Fever, Toothache, Muscle Pain", "Absorbed twice as fast. Effective for headache and fever relief.", 15.50, 50, "panadol.png"),
        new Medication("Vitamin C 500mg", "Blackmores", "Tablet", "Supplement", "Weak Immunity, Cold, Flu Prevention", "Supports immune system health. Reduces cold duration.", 35.00, 100, "default.png"),
        new Medication("Cough Syrup", "HURIX'S", "Liquid", "Cough Relief", "Dry Cough, Sore Throat, Phlegm", "Herbal formula for cough and sore throat relief.", 12.00, 20, "default.png"),
        new Medication("Surgical Face Mask", "Neutrovis", "Equipment", "Protection", "Virus Protection, Dust, Haze", "3-ply medical grade mask.", 0.50, 200, "default.png")
      )

      smartData.foreach(MedicationDAO.save)

      // 2. Insert Stochastic (Random) Data
      val random = new Random()
      val remainingCount = count - smartData.length

      if remainingCount > 0 then
        for i <- 1 to remainingCount do
          val brand = brands(random.nextInt(brands.length))
          val product = products(random.nextInt(products.length))
          val variant = variants(random.nextInt(variants.length))
          val category = categories(random.nextInt(categories.length))
          val form = forms(random.nextInt(forms.length))

          val numSymptoms = random.nextInt(3) + 1
          val selectedSymptoms = random.shuffle(symptomPool).take(numSymptoms).mkString(", ")

          val fullName = s"$brand $product - $variant"
          val description = s"High quality $category product from $brand. Formulated as $form. Suitable for treating $selectedSymptoms."

          // Generate realistic pricing with floating point precision handling
          val price = 10.0 + (random.nextInt(140) + random.nextDouble())
          val finalPrice = BigDecimal(price).setScale(2, BigDecimal.RoundingMode.HALF_UP).toDouble
          val stock = random.nextInt(100) + 1

          val med = new Medication(fullName, brand, form, category, selectedSymptoms, description, finalPrice, stock, defaultImage)
          MedicationDAO.save(med)

  /**
   * Simulates historical transaction data for analytical purposes.
   * Generates mock orders for the years 2024 and 2025 to visualize sales trends in the dashboard.
   */
  private def seedHistoryOrders(): Unit =
    // Check existing record count to prevent data duplication
    val orderCount = DB readOnly { implicit session =>
      sql"select count(*) from app_order".map(_.long(1)).single.apply().getOrElse(0L)
    }

    if orderCount > 10 then
      println("WARN: Orders already exist. Skipping history seed.")
    else
      println("INFO: Seeding historical orders for 2024 & 2025...")

      val allMeds = MedicationDAO.getAll()
      if allMeds.nonEmpty then

        val random = new Random()
        val users = Seq("user", "admin")
        val years = Seq(2024, 2025)

        // Execute batch insertion within a single transaction for atomicity
        DB localTx { implicit session =>
          for year <- years do
            // Randomize order volume per year to create realistic variance
            val ordersPerYear = 30 + random.nextInt(20)

            for _ <- 1 to ordersPerYear do
              // Generate valid timestamp components
              val month = random.nextInt(12) + 1
              val day = random.nextInt(28) + 1
              val hour = random.nextInt(24)
              val minute = random.nextInt(60)
              val dateStr = f"$year-$month%02d-$day%02d $hour%02d:$minute%02d:00"

              // Create random cart items
              val itemsCount = random.nextInt(4) + 1
              val orderItems = (1 to itemsCount).map { _ =>
                val med = allMeds(random.nextInt(allMeds.length))
                val qty = random.nextInt(3) + 1
                (med, qty)
              }

              val totalAmount = orderItems.map { case (m, q) => m.price.value * q }.sum
              val user = users(random.nextInt(users.length))

              // 1. Insert Order Record and retrieve generated Primary Key
              val orderId = sql"""
                INSERT INTO app_order (username, order_date, total_amount, status, payment_method)
                VALUES ($user, $dateStr, $totalAmount, 'Completed', 'Credit Card')
              """.updateAndReturnGeneratedKey.apply().toInt

              // 2. Insert Associated Order Items
              orderItems.foreach { case (med, qty) =>
                sql"""
                  INSERT INTO order_item (order_id, med_name, quantity, price)
                  VALUES ($orderId, ${med.name.value}, $qty, ${med.price.value})
                """.update.apply()
              }
        }
        println("SUCCESS: Historical orders seeded!")

end DatabaseSeeder