package pharmacare.util

import pharmacare.model.Medication
import pharmacare.dao.MedicationDAO
import scala.util.Random

object DatabaseSeeder {

  private val brands = Seq(
    "Panadol", "Nurofen", "Strepsils", "Vicks", "Blackmores",
    "Swisse", "Dettol", "Eucerin", "Cetaphil", "Colgate",
    "Gaviscon", "Zyrtec", "Clarilyn", "Neurobion", "Tiger Balm"
  )

  private val products = Seq(
    "Paracetamol", "Cough Syrup", "Vitamin C", "Fish Oil", "Multivitamin",
    "Lozenges", "Nasal Spray", "Pain Relief", "Skin Cream", "Face Wash",
    "Hand Sanitizer", "Bandages", "Antiseptic Liquid", "Muscle Rub", "Eye Drops"
  )

  private val variants = Seq(
    "Extra Strength", "Fast Acting", "for Kids", "Night Time", "Non-Drowsy",
    "Lemon Flavor", "Menthol", "500mg", "1000mg", "Pack of 24",
    "Daily Support", "Sensitive Skin", "Advanced Care", "Herbal", "Original"
  )

  private val categories = Seq(
    "Pain Relief", "Supplements", "First Aid", "Skincare", "General Health", "Cold & Flu"
  )

  // Ensure this image exists in your resources/pharmacare/images/ directory
  private val defaultImage = "images/default_product.png"

  def seed(count: Int = 100): Unit = {
    // Check if data already exists to prevent duplicates
    val currentData = MedicationDAO.getAll()
    if (currentData.nonEmpty) {
      println(s"WARN: Database already has ${currentData.size} items. Skipping seed.")
      return
    }

    println(s"INFO: Seeding database with $count items...")

    val random = new Random()

    for (i <- 1 to count) {
      val brand = brands(random.nextInt(brands.length))
      val product = products(random.nextInt(products.length))
      val variant = variants(random.nextInt(variants.length))
      val category = categories(random.nextInt(categories.length))

      val fullName = s"$brand $product - $variant"
      val description = s"High quality $category product from $brand. Suitable for daily use."

      // Random price between 10.0 and 150.0
      val price = 10.0 + (random.nextInt(140) + random.nextDouble())
      val finalPrice = BigDecimal(price).setScale(2, BigDecimal.RoundingMode.HALF_UP).toDouble

      val stock = random.nextInt(100) + 1

      // Matching the 6-parameter constructor in Medication.scala
      val med = new Medication(
        fullName,      // nameS
        category,      // categoryS
        description,   // descriptionS
        finalPrice,    // priceD
        stock,         // stockI
        defaultImage   // imagePathS
      )

      MedicationDAO.save(med)
    }

    println("SUCCESS: Database seeding completed!")
  }
}