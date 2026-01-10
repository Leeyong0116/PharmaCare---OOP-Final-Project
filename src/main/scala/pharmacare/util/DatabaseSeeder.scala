package pharmacare.util

import pharmacare.model.{Medication, Admin, Customer}
import pharmacare.dao.{MedicationDAO, UserDAO}
import scalikejdbc.* // Required for SQL operations
import scala.util.Random

object DatabaseSeeder {

  private val brands = Seq("Panadol", "Nurofen", "Strepsils", "Vicks", "Blackmores", "Swisse", "Dettol", "Eucerin", "Colgate", "HURIX'S", "Neutrovis", "Bayer", "Pfizer", "GSK")
  private val products = Seq("Paracetamol", "Cough Syrup", "Vitamin C", "Fish Oil", "Lozenges", "Nasal Spray", "Pain Relief", "Cream", "Face Wash", "Sanitizer", "Bandages", "Eye Drops")
  private val variants = Seq("Extra Strength", "Fast Acting", "Kids", "Night", "Non-Drowsy", "Lemon", "Menthol", "500mg", "Herbal", "Original")
  private val categories = Seq("Pain Relief", "Supplements", "First Aid", "Skincare", "General Health", "Cold & Flu")
  private val forms = Seq("Tablet", "Capsule", "Liquid", "Syrup", "Cream", "Gel", "Spray", "Equipment")

  private val symptomPool = Seq("Headache", "Fever", "Cough", "Flu", "Sore Throat", "Muscle Pain", "Back Pain", "Itchy Skin", "Rash", "Fatigue", "Runny Nose", "Indigestion", "Cut", "Weak Immunity")

  private val defaultImage = "images/default_product.png"

  def seed(count: Int = 50): Unit = {
    seedUsers()
    seedMedications(count)
    seedHistoryOrders() // [NEW] Generate historical data
  }

  private def seedUsers(): Unit = {
    if (UserDAO.find("admin").isEmpty) {
      UserDAO.save(new Admin("admin", "admin123"))
      println("INFO: Admin account seeded.")
    }

    if (UserDAO.find("user").isEmpty) {
      UserDAO.save(new Customer("user", "user123", "No.123 Jalan ABC", "Selangor", 25, "Female"))
      println("INFO: Customer account seeded.")
    }
  }

  private def seedMedications(count: Int): Unit = {
    // We check existing meds, but don't return immediately because we might still need to seed orders
    if (MedicationDAO.getAll().nonEmpty) {
      println("WARN: Medication data exists. Skipping medication seed.")
    } else {
      println(s"INFO: Seeding medications (Smart + Random, Total: $count)...")

      val smartData = Seq(
        new Medication("Panadol Actifast", "GSK", "Tablet", "Painkiller", "Headache, Fever, Toothache, Muscle Pain", "Absorbed twice as fast. Effective for headache and fever relief.", 15.50, 50, "panadol.png"),
        new Medication("Vitamin C 500mg", "Blackmores", "Tablet", "Supplement", "Weak Immunity, Cold, Flu Prevention", "Supports immune system health. Reduces cold duration.", 35.00, 100, "default.png"),
        new Medication("Cough Syrup", "HURIX'S", "Liquid", "Cough Relief", "Dry Cough, Sore Throat, Phlegm", "Herbal formula for cough and sore throat relief.", 12.00, 20, "default.png"),
        new Medication("Surgical Face Mask", "Neutrovis", "Equipment", "Protection", "Virus Protection, Dust, Haze", "3-ply medical grade mask.", 0.50, 200, "default.png")
      )

      smartData.foreach(MedicationDAO.save)

      val random = new Random()
      val remainingCount = count - smartData.length

      if (remainingCount > 0) {
        for (i <- 1 to remainingCount) {
          val brand = brands(random.nextInt(brands.length))
          val product = products(random.nextInt(products.length))
          val variant = variants(random.nextInt(variants.length))
          val category = categories(random.nextInt(categories.length))
          val form = forms(random.nextInt(forms.length))

          val numSymptoms = random.nextInt(3) + 1
          val selectedSymptoms = random.shuffle(symptomPool).take(numSymptoms).mkString(", ")

          val fullName = s"$brand $product - $variant"
          val description = s"High quality $category product from $brand. Formulated as $form. Suitable for treating $selectedSymptoms."

          val price = 10.0 + (random.nextInt(140) + random.nextDouble())
          val finalPrice = BigDecimal(price).setScale(2, BigDecimal.RoundingMode.HALF_UP).toDouble
          val stock = random.nextInt(100) + 1

          val med = new Medication(fullName, brand, form, category, selectedSymptoms, description, finalPrice, stock, defaultImage)
          MedicationDAO.save(med)
        }
      }
    }
  }

  // [NEW] Generate dummy orders for 2024 and 2025
  private def seedHistoryOrders(): Unit = {
    // Check if orders already exist to prevent duplicates
    val orderCount = DB readOnly { implicit session =>
      sql"select count(*) from app_order".map(_.long(1)).single.apply().getOrElse(0L)
    }

    if (orderCount > 10) {
      println("WARN: Orders already exist. Skipping history seed.")
      return
    }

    println("INFO: Seeding historical orders for 2024 & 2025...")

    val allMeds = MedicationDAO.getAll()
    if (allMeds.isEmpty) return

    val random = new Random()
    val users = Seq("user", "admin")
    val years = Seq(2024, 2025)

    DB localTx { implicit session =>
      for (year <- years) {
        // Generate random number of orders per year
        val ordersPerYear = 30 + random.nextInt(20)

        for (_ <- 1 to ordersPerYear) {
          // Generate random date
          val month = random.nextInt(12) + 1
          val day = random.nextInt(28) + 1
          val hour = random.nextInt(24)
          val minute = random.nextInt(60)
          val dateStr = f"$year-$month%02d-$day%02d $hour%02d:$minute%02d:00"

          // Select random items
          val itemsCount = random.nextInt(4) + 1
          val orderItems = (1 to itemsCount).map { _ =>
            val med = allMeds(random.nextInt(allMeds.length))
            val qty = random.nextInt(3) + 1
            (med, qty)
          }

          val totalAmount = orderItems.map { case (m, q) => m.price.value * q }.sum
          val user = users(random.nextInt(users.length))

          // Insert Order
          val orderId = sql"""
            INSERT INTO app_order (username, order_date, total_amount, status, payment_method)
            VALUES ($user, $dateStr, $totalAmount, 'Completed', 'Credit Card')
          """.updateAndReturnGeneratedKey.apply().toInt

          // Insert Order Items
          orderItems.foreach { case (med, qty) =>
            sql"""
              INSERT INTO order_item (order_id, med_name, quantity, price)
              VALUES ($orderId, ${med.name.value}, $qty, ${med.price.value})
            """.update.apply()
          }
        }
      }
    }
    println("SUCCESS: Historical orders seeded!")
  }
}