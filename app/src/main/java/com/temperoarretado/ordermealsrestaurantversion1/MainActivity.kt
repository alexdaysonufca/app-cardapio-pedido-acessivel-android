package com.temperoarretado.ordermealsrestaurantversion1

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.temperoarretado.ordermealsrestaurantversion1.databinding.ActivityMainBinding
import com.temperoarretado.ordermealsrestaurantversion1.model.TableSession
import com.temperoarretado.ordermealsrestaurantversion1.ui.login.ClientNameError
import com.temperoarretado.ordermealsrestaurantversion1.ui.login.LoginValidator
import com.temperoarretado.ordermealsrestaurantversion1.ui.login.TableCodeError
import com.temperoarretado.ordermealsrestaurantversion1.util.AudioDescriptionPlayer

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var audioDescriptionPlayer: AudioDescriptionPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyEdgeToEdgeInsets()
        setupAccessibilitySemantics()
        setupAudioDescription()
        setupInputListeners()
        setupClickListeners()
    }

    override fun onPause() {
        super.onPause()
        audioDescriptionPlayer.stop()
    }

    override fun onDestroy() {
        audioDescriptionPlayer.release()
        super.onDestroy()
    }

    private fun applyEdgeToEdgeInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupAccessibilitySemantics() {
        binding.layoutContactWhatsapp.contentDescription = getString(
            R.string.cd_contact_whatsapp,
            getString(R.string.text_Number_of_Whatsapp)
        )
        binding.layoutContactInstagram.contentDescription = getString(
            R.string.cd_contact_instagram,
            getString(R.string.text_Instagram_of_Restaurant)
        )
        ViewCompat.setStateDescription(
            binding.btnCoverAudioDescription,
            getString(R.string.state_stopped_audio)
        )
    }

    private fun setupAudioDescription() {
        audioDescriptionPlayer = AudioDescriptionPlayer(
            context = this,
            onStateChanged = { activeId ->
                val isPlaying = activeId == COVER_AUDIO_ID
                binding.btnCoverAudioDescription.setText(
                    if (isPlaying) R.string.btn_stop_audio_description else R.string.btn_cover_audio_description
                )
                binding.btnCoverAudioDescription.setIconResource(
                    if (isPlaying) R.drawable.ic_stop_audio else R.drawable.ic_audio_description
                )
                ViewCompat.setStateDescription(
                    binding.btnCoverAudioDescription,
                    getString(if (isPlaying) R.string.state_playing_audio else R.string.state_stopped_audio)
                )
            },
            onUnavailable = {
                Toast.makeText(this, R.string.error_tts_unavailable, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun setupInputListeners() {
        binding.editNameOfClient.doAfterTextChanged {
            binding.inputLayoutClientName.error = null
        }
        binding.editPasswordOfTable.doAfterTextChanged {
            binding.inputLayoutTablePassword.error = null
        }
        binding.editPasswordOfTable.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else {
                false
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnCoverAudioDescription.setOnClickListener {
            audioDescriptionPlayer.toggle(
                itemId = COVER_AUDIO_ID,
                descriptionText = getString(R.string.description_Image_cover)
            )
        }
        binding.buttonLogin.setOnClickListener {
            attemptLogin()
        }
        binding.layoutContactWhatsapp.setOnClickListener {
            openExternalUrl(getString(R.string.whatsapp_url))
        }
        binding.layoutContactInstagram.setOnClickListener {
            openExternalUrl(getString(R.string.instagram_url))
        }
    }

    private fun attemptLogin() {
        val clientName = binding.editNameOfClient.text?.toString().orEmpty()
        val tableCode = binding.editPasswordOfTable.text?.toString().orEmpty()
        val result = LoginValidator.validate(clientName, tableCode)

        binding.inputLayoutClientName.error = when (result.clientNameError) {
            ClientNameError.EMPTY -> getString(R.string.error_client_name_empty)
            ClientNameError.TOO_SHORT -> getString(R.string.error_client_name_short)
            null -> null
        }

        binding.inputLayoutTablePassword.error = when (result.tableCodeError) {
            TableCodeError.EMPTY -> getString(R.string.error_table_code_empty)
            TableCodeError.TOO_SHORT -> getString(R.string.error_table_code_short)
            null -> null
        }

        if (result.isValid) {
            val session = TableSession(
                clientName = clientName.trim(),
                tableCode = tableCode.trim()
            )
            goRestaurantMainMenu(session)
        }
    }

    private fun goRestaurantMainMenu(session: TableSession) {
        val intent = RestaurantMainMenu.createIntent(this, session)
        startActivity(intent)
    }

    private fun openExternalUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_open_external_app, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val COVER_AUDIO_ID = "cover_image"
    }
}
