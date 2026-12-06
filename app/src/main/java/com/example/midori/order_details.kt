package com.example.midori

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class order_details : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()

    // DECLARE VARIABLES
    // Size
    private lateinit var tvSizeTxt: TextView
    private lateinit var rgSize: RadioGroup
    private lateinit var rbRegular: RadioButton
    private lateinit var rbLarge: RadioButton

    // Sugar Level
    private lateinit var tvSugarLevelTxt: TextView
    private lateinit var rgSugarLevel: RadioGroup
    private lateinit var rb0: RadioButton
    private lateinit var rb25: RadioButton
    private lateinit var rb50: RadioButton
    private lateinit var rb100: RadioButton

    // Ice Level
    private lateinit var tvIceLevelTxt: TextView
    private lateinit var rgIceLevel: RadioGroup
    private lateinit var rbNoIce: RadioButton
    private lateinit var rbLessIce: RadioButton
    private lateinit var rbRegularIce: RadioButton

    // Milk Option
    private lateinit var tvMilkOptTxt: TextView
    private lateinit var rgMilkOption: RadioGroup
    private lateinit var rbFreshMilk: RadioButton
    private lateinit var rbOatMilk: RadioButton

    // Add Ons
    private lateinit var tvAddOnsTxt: TextView
    private lateinit var llExtraMatcha: LinearLayout
    private lateinit var llCreamFoam: LinearLayout
    private lateinit var cbExtraMatcha: CheckBox
    private lateinit var cbCreamFoam: CheckBox

    // Quantity
    private lateinit var btnMinus: Button
    private lateinit var btnPlus: Button
    private lateinit var tvQuantityCount: TextView

    // Add to Bag
    private lateinit var tvProductPriceOD: TextView
    private lateinit var btnAddBagMenu: Button

    // Menu Item
    private var currentMenuItem: MenuItem? = null
    private var quantity: Int = 1


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_details)

        // Checks if an authenticated user is logged in
        if (auth.currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Back button
        val btnArrow = findViewById<ImageButton>(R.id.btnArrow)
        btnArrow.setOnClickListener {
            finish()
        }

        // Bind Views
        tvSizeTxt = findViewById(R.id.tvSizeTxt)
        rgSize = findViewById(R.id.rgSize)
        rbRegular = findViewById(R.id.rbRegular)
        rbLarge = findViewById(R.id.rbLarge)

        tvSugarLevelTxt = findViewById(R.id.tvSugarLevelTxt)
        rgSugarLevel = findViewById(R.id.rgSugarLevel)
        rb0 = findViewById(R.id.rb0)
        rb25 = findViewById(R.id.rb25)
        rb50 = findViewById(R.id.rb50)
        rb100 = findViewById(R.id.rb100)

        tvIceLevelTxt = findViewById(R.id.tvIceLevelTxt)
        rgIceLevel = findViewById(R.id.rgIceLevel)
        rbNoIce = findViewById(R.id.rbNoIce)
        rbLessIce = findViewById(R.id.rbLessIce)
        rbRegularIce = findViewById(R.id.rbRegularIce)

        tvMilkOptTxt = findViewById(R.id.tvMilkOptTxt)
        rgMilkOption = findViewById(R.id.rgMilkOption)
        rbFreshMilk = findViewById(R.id.rbFreshMilk)
        rbOatMilk = findViewById(R.id.rbOatMilk)

        tvAddOnsTxt = findViewById(R.id.tvAddOnsTxt)
        llExtraMatcha = findViewById(R.id.llExtraMatcha)
        llCreamFoam = findViewById(R.id.llCreamFoam)
        cbExtraMatcha = findViewById(R.id.cbExtraMatcha)
        cbCreamFoam = findViewById(R.id.cbCreamFoam)

        btnMinus = findViewById(R.id.btnMinus)
        btnPlus = findViewById(R.id.btnPlus)
        tvQuantityCount = findViewById(R.id.tvQuantityCount)

        val tvExtraMatchaPrice = findViewById<TextView>(R.id.tvExtraMatchaPrice)
        val tvCreamFoamPrice = findViewById<TextView>(R.id.tvCreamFoamPrice)

        tvProductPriceOD = findViewById(R.id.tvProductPriceOD)
        btnAddBagMenu = findViewById(R.id.btnAddBagMenu)


        // Automatically update price display depending on OptionPrices
            // ADD-ON Extra Matcha
            tvExtraMatchaPrice.text = "+₱${"%.2f".format(OptionPrices.ADDON_EXTRA_MATCHA_PRICE)}"
            // ADD-ON Cream Foam
            tvCreamFoamPrice.text = "+₱${"%.2f".format(OptionPrices.ADDON_CREAM_FOAM_PRICE)}"
            // SIZE Large
            rbLarge.text = "Large · 16 oz\n+₱${"%.2f".format(OptionPrices.SIZE_LARGE_EXTRA)}"


        // Change Quantity
        tvQuantityCount.text = quantity.toString()
            // MINUS
            btnMinus.setOnClickListener {
                if (quantity > 1) {
                    quantity--
                    tvQuantityCount.text = quantity.toString()
                    updateCalculatedPrice()
                }
            }
            // ADD
            btnPlus.setOnClickListener {
                quantity++
                tvQuantityCount.text = quantity.toString()
                updateCalculatedPrice()
            }


        // Default selections
        rbRegular.isChecked = true
        rb100.isChecked = true
        rbRegularIce.isChecked = true
        rbFreshMilk.isChecked = true

        // Update Backgrounds and Calculated Price Depending on Selected Option
        updateRadioGroupBackgrounds(rgSize)
        updateRadioGroupBackgrounds(rgSugarLevel)
        updateRadioGroupBackgrounds(rgIceLevel)
        updateRadioGroupBackgrounds(rgMilkOption)

        rgSize.setOnCheckedChangeListener { group, _ ->
            updateRadioGroupBackgrounds(group)
            updateCalculatedPrice()
        }
        rgSugarLevel.setOnCheckedChangeListener { group, _ ->
            updateRadioGroupBackgrounds(group)
        }
        rgIceLevel.setOnCheckedChangeListener { group, _ ->
            updateRadioGroupBackgrounds(group)
        }
        rgMilkOption.setOnCheckedChangeListener { group, _ ->
            updateRadioGroupBackgrounds(group)
        }

        cbExtraMatcha.setOnCheckedChangeListener { _, _ ->
            updateCalculatedPrice()
        }
        cbCreamFoam.setOnCheckedChangeListener { _, _ ->
            updateCalculatedPrice()
        }


        // Retrieve MenuItem chosen by the user on menu page
        val menuItem = intent.getSerializableExtra("menu_item") as? MenuItem
        currentMenuItem = menuItem

        if (menuItem != null) {
            val tvProductNameOD = findViewById<TextView>(R.id.tvProductNameOD)
            val ivProductPhotoOD = findViewById<ImageView>(R.id.ivProductPhotoOD)

            // Display Food Name and Price
            tvProductNameOD.text = menuItem.foodName
            tvProductPriceOD.text = "from ${formatPrice(menuItem.basePrice)}"

            // Display Image
            val imageResId = resources.getIdentifier(menuItem.image, "drawable", packageName)
            if (imageResId != 0) {
                ivProductPhotoOD.setImageResource(imageResId)
            } else {
                ivProductPhotoOD.setImageResource(R.drawable.matcha_latte)
            }

            // Beverage VS Pastries OPTIONS
            val itemIsPastry = isPastry(menuItem)
            if (itemIsPastry) {
                // Hide drink option sections for Pastries
                tvSizeTxt.visibility = View.GONE
                rgSize.visibility = View.GONE
                tvSugarLevelTxt.visibility = View.GONE
                rgSugarLevel.visibility = View.GONE
                tvIceLevelTxt.visibility = View.GONE
                rgIceLevel.visibility = View.GONE
                tvMilkOptTxt.visibility = View.GONE
                rgMilkOption.visibility = View.GONE
                tvAddOnsTxt.visibility = View.GONE
                llExtraMatcha.visibility = View.GONE
                llCreamFoam.visibility = View.GONE
            } else {
                // Show drink options for Beverages
                tvSizeTxt.visibility = View.VISIBLE
                rgSize.visibility = View.VISIBLE
                tvSugarLevelTxt.visibility = View.VISIBLE
                rgSugarLevel.visibility = View.VISIBLE
                tvIceLevelTxt.visibility = View.VISIBLE
                rgIceLevel.visibility = View.VISIBLE
                tvMilkOptTxt.visibility = View.VISIBLE
                rgMilkOption.visibility = View.VISIBLE
                tvAddOnsTxt.visibility = View.VISIBLE
                llExtraMatcha.visibility = View.VISIBLE
                llCreamFoam.visibility = View.VISIBLE
            }

            updateCalculatedPrice()

            // Add to Bag
            btnAddBagMenu.setOnClickListener {
                // Set Unit Price Depending on Chosen Options
                val unitPrice = if (itemIsPastry) menuItem.basePrice else calculateUnitPrice(menuItem.basePrice)

                // Set Selected Size
                val selectedSize = if (itemIsPastry) "" else (if (rbLarge.isChecked) "Large" else "Regular")

                // Set Selected Sugar Level
                val selectedSugar = if (itemIsPastry) "" else when {
                    rb0.isChecked -> "0%"
                    rb25.isChecked -> "25%"
                    rb50.isChecked -> "50%"
                    else -> "100%"
                }

                // Set Selected Ice Level
                val selectedIce = if (itemIsPastry) "" else when {
                    rbNoIce.isChecked -> "No Ice"
                    rbLessIce.isChecked -> "Less Ice"
                    else -> "Regular"
                }

                // Set Selected Milk
                val selectedMilk = if (itemIsPastry) "" else (if (rbOatMilk.isChecked) "Oat Milk" else "Fresh Milk")

                // Set Selected Add Ons
                val addOnsList = mutableListOf<String>()
                if (!itemIsPastry) {
                    if (cbExtraMatcha.isChecked) addOnsList.add("Extra Matcha")
                    if (cbCreamFoam.isChecked) addOnsList.add("Cream Foam")
                }

                // Create CartItem object to represent one item in the cart
                val cartItem = CartItem(
                    foodName = menuItem.foodName,
                    basePrice = menuItem.basePrice,
                    unitPrice = unitPrice,
                    quantity = quantity,
                    size = selectedSize,
                    sugarLevel = selectedSugar,
                    iceLevel = selectedIce,
                    milkOption = selectedMilk,
                    addOns = addOnsList,
                    image = menuItem.image
                )
                // Store the CartItem to the CartManager (which stores all CartItems)
                CartManager.addItem(cartItem)

                Toast.makeText(this, "Added ${menuItem.foodName} to bag!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }


    // Checks if category is pastry
    private fun isPastry(item: MenuItem): Boolean {
        val cat = item.category.trim().lowercase()
        return cat.contains("pastry")
    }


    // Compute unit price depending on selected options
    private fun calculateUnitPrice(basePrice: Double): Double {
        var unitPrice = basePrice
        if (rbLarge.isChecked) {
            unitPrice += OptionPrices.SIZE_LARGE_EXTRA
        }
        if (cbExtraMatcha.isChecked) {
            unitPrice += OptionPrices.ADDON_EXTRA_MATCHA_PRICE
        }
        if (cbCreamFoam.isChecked) {
            unitPrice += OptionPrices.ADDON_CREAM_FOAM_PRICE
        }
        return unitPrice
    }


    // Displays calculated price on the add to bag button
    private fun updateCalculatedPrice() {
        val menuItem = currentMenuItem ?: return
        val itemIsPastry = isPastry(menuItem)

        val unitPrice = if (itemIsPastry) menuItem.basePrice else calculateUnitPrice(menuItem.basePrice)
        val totalPrice = unitPrice * quantity
        val priceStr = formatPrice(totalPrice)
        btnAddBagMenu.text = "Add to Bag · $priceStr"
    }


    // Formats Price
    private fun formatPrice(price: Double): String {
        return if (price % 1.0 == 0.0) {
            "₱ ${price.toInt()}.00"
        } else {
            "₱ ${"%.2f".format(price)}"
        }
    }


    // Updates the background of chosen options
    private fun updateRadioGroupBackgrounds(radioGroup: RadioGroup) {
        for (i in 0 until radioGroup.childCount) {
            val child = radioGroup.getChildAt(i)
            if (child is RadioButton) {
                if (child.isChecked) {
                    child.setBackgroundResource(R.drawable.selected)
                } else {
                    child.setBackgroundResource(R.drawable.unselected)
                }
            }
        }
    }
}