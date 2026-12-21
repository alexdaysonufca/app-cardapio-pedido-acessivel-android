package com.temperoarretado.ordermealsrestaurantversion1

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.temperoarretado.ordermealsrestaurantversion1.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        binding.buttonLogin.setOnClickListener {

            goRestaurantMainMenu()
        }
    }
    private fun goRestaurantMainMenu() {

        val restaurantMainMenu = Intent(this, RestaurantMainMenu::class.java)
        startActivity(restaurantMainMenu)
    }
}