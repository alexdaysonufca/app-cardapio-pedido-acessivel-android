package com.temperoarretado.ordermealsrestaurantversion1

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.temperoarretado.ordermealsrestaurantversion1.databinding.ActivityRestaurantMainMenuBinding

class RestaurantMainMenu : AppCompatActivity() {

    private lateinit var binding: ActivityRestaurantMainMenuBinding
    var clicked = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRestaurantMainMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val darkGray = ContextCompat.getColor(this, R.color.dark_gray)
        val white = ContextCompat.getColor(this, R.color.white)

        binding.buttonAll.setOnClickListener {
            clicked = true
            if (clicked) {
                binding.buttonAll.setBackgroundResource(R.drawable.bg_button_enabled)
                binding.buttonAll.setTextColor(white)
                binding.buttonStarter.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonStarter.setTextColor(darkGray)
                binding.buttonMainCourse.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonMainCourse.setTextColor(darkGray)
                binding.buttonDrinks.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonDrinks.setTextColor(darkGray)
                binding.buttonDesserts.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonDesserts.setTextColor(darkGray)
                binding.recyclerViewProducts.visibility = View.INVISIBLE
                binding.textListTitle.text = "Todos"
                // Fazendo rolar para a posição horizontal inicial.
                binding.horizontalScrollView.smoothScrollTo(0, 0)
            }
        }


        binding.buttonStarter.setOnClickListener {
            clicked = true
            if (clicked) {
                binding.buttonStarter.setBackgroundResource(R.drawable.bg_button_enabled)
                binding.buttonStarter.setTextColor(white)
                binding.buttonAll.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonAll.setTextColor(darkGray)
                binding.buttonMainCourse.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonMainCourse.setTextColor(darkGray)
                binding.buttonDrinks.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonDrinks.setTextColor(darkGray)
                binding.buttonDesserts.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonDesserts.setTextColor(darkGray)
                binding.recyclerViewProducts.visibility = View.INVISIBLE
                binding.textListTitle.text = "Entradas"
                // Fazendo rolar para a posição horizontal inicial.
                binding.horizontalScrollView.smoothScrollTo(0, 0)
            }
        }

        binding.buttonMainCourse.setOnClickListener {
            clicked = true
            if (clicked) {
                binding.buttonMainCourse.setBackgroundResource(R.drawable.bg_button_enabled)
                binding.buttonMainCourse.setTextColor(white)
                binding.buttonAll.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonAll.setTextColor(darkGray)
                binding.buttonStarter.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonStarter.setTextColor(darkGray)
                binding.buttonDrinks.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonDrinks.setTextColor(darkGray)
                binding.buttonDesserts.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonDesserts.setTextColor(darkGray)
                binding.recyclerViewProducts.visibility = View.INVISIBLE
                binding.textListTitle.text = "Prato Principal"
                // Capturando a largura do elemento seguinte.
                val larguraDoElemento = binding.buttonDrinks.getWidth()
                // Índice do elemento anterior???
                val anteriorElementoPosicao = 1
                //A coordenada X é a distância horizontal do canto esquerdo do ScrollView horizontal até o canto esquerdo do elemento.
                binding.horizontalScrollView.smoothScrollTo(anteriorElementoPosicao * larguraDoElemento, 0
                )
            }
        }
        binding.buttonDrinks.setOnClickListener {
            clicked = true
            if (clicked) {
                binding.buttonDrinks.setBackgroundResource(R.drawable.bg_button_enabled)
                binding.buttonDrinks.setTextColor(white)
                binding.buttonAll.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonAll.setTextColor(darkGray)
                binding.buttonStarter.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonStarter.setTextColor(darkGray)
                binding.buttonMainCourse.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonMainCourse.setTextColor(darkGray)
                binding.buttonDesserts.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonDesserts.setTextColor(darkGray)
                binding.recyclerViewProducts.visibility = View.INVISIBLE
                binding.textListTitle.text = "Bebidas"
                // Capturando a largura do elemento seguinte.
                val larguraDoElemento = binding.buttonDesserts.getWidth()
                // Índice do elemento anterior???
                val anteriorElementoPosicao = 2
                binding.horizontalScrollView.smoothScrollTo(anteriorElementoPosicao * larguraDoElemento, 0
                )
            }
        }
        binding.buttonDesserts.setOnClickListener {
            clicked = true
            if (clicked) {
                binding.buttonDesserts.setBackgroundResource(R.drawable.bg_button_enabled)
                binding.buttonDesserts.setTextColor(white)
                binding.buttonAll.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonAll.setTextColor(darkGray)
                binding.buttonStarter.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonStarter.setTextColor(darkGray)
                binding.buttonMainCourse.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonMainCourse.setTextColor(darkGray)
                binding.buttonDrinks.setBackgroundResource(R.drawable.bg_button_disabled)
                binding.buttonDrinks.setTextColor(darkGray)
                binding.recyclerViewProducts.visibility = View.INVISIBLE
                binding.textListTitle.text = "Sobremesas"
                // Capturando a largura do elemento seguinte.
                val larguraDoElemento = binding.buttonDesserts.getWidth()
                // Índice do elemento anterior???
                val anteriorElementoPosicao = 3
                binding.horizontalScrollView.smoothScrollTo(anteriorElementoPosicao * larguraDoElemento, 0
                )
            }
        }

    }
}


