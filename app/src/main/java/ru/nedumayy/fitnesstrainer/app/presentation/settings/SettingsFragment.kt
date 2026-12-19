package ru.nedumayy.fitnesstrainer.app.presentation.settings

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import android.widget.EditText
import android.widget.LinearLayout
import android.text.InputType
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import ru.nedumayy.fitnesstrainer.R
import ru.nedumayy.fitnesstrainer.app.common.Resource
import ru.nedumayy.fitnesstrainer.app.common.USER_ID_KEY
import ru.nedumayy.fitnesstrainer.app.common.USER_SHARED_PREF_KEY
import ru.nedumayy.fitnesstrainer.app.presentation.app.App
import ru.nedumayy.fitnesstrainer.app.presentation.factory.ViewModelFactory
import ru.nedumayy.fitnesstrainer.databinding.FragmentSettingsBinding
import kotlinx.coroutines.launch
import javax.inject.Inject


class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding: FragmentSettingsBinding
        get() = _binding ?: throw RuntimeException("FragmentSettingsBinding == null")

    @Inject
    lateinit var viewModelFactory: ViewModelFactory
    private val viewModel by lazy {
        ViewModelProvider(this, viewModelFactory)[SettingsViewModel::class.java]
    }

    private lateinit var currentUserId: String
    private lateinit var userIdSharedPreferences: SharedPreferences

    override fun onAttach(context: Context) {
        super.onAttach(context)
        (context.applicationContext as App).component.inject(this@SettingsFragment)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Получаем id пользователя
        userIdSharedPreferences = requireActivity()
            .getSharedPreferences(
                USER_SHARED_PREF_KEY,
                AppCompatActivity.MODE_PRIVATE
            )
        currentUserId = userIdSharedPreferences.getString(USER_ID_KEY, null) ?: ""
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val alertDialog = AlertDialog.Builder(requireContext())

        if (currentUserId.isEmpty()) {
            launchLoginFragment()
        } else {
            viewModel.loadDataForUser(currentUserId)
        }

        userInfoObserver()
        binding.buttonEditProfile.setOnClickListener { showEditProfileDialog() }
        //Выход из аккаунта
        logOutAccount(alertDialog)
        // Удаление аккаунта
        deleteAccount(alertDialog)
        // Выход из настроек
        binding.textViewBack.setOnClickListener {
            launchDashboardFragment()
        }
        onBackFragment()
    }

    private fun showEditProfileDialog() {
        val user = (viewModel.userInfo.value as? Resource.Success)?.data ?: return
        val context = requireContext()
        val container = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 8, 48, 0) }
        fun field(label: String, value: String, numeric: Boolean = false): EditText {
            val input = EditText(context).apply {
                hint = label
                setText(value.filterNot { it.isLetter() }.trim())
                if (numeric) inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            }
            if (!numeric) input.setText(value)
            container.addView(input)
            return input
        }
        val nickname = field(getString(R.string.nickname_label), user.nickname)
        val weight = field(getString(R.string.weight), user.weight, true)
        val target = field(getString(R.string.target_weight_label), user.targetWeight, true)
        val height = field(getString(R.string.height), user.height, true)
        AlertDialog.Builder(context).setTitle(R.string.edit_profile).setView(container)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save, null).create().also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val n = nickname.text.toString().trim()
                        val w = weight.text.toString().trim().replace(',', '.')
                        val t = target.text.toString().trim().replace(',', '.')
                        val h = height.text.toString().trim().replace(',', '.')
                        val wv = w.toDoubleOrNull(); val tv = t.toDoubleOrNull(); val hv = h.toDoubleOrNull()
                        if (n.isBlank() || wv == null || wv !in 25.0..300.0 ||
                            tv == null || tv !in 25.0..300.0 ||
                            hv == null || hv !in 100.0..250.0
                        ) {
                            Toast.makeText(context, "Enter a nickname, weights 25–300 kg and height 100–250 cm", Toast.LENGTH_LONG).show()
                            return@setOnClickListener
                        }
                        viewModel.updateProfile(currentUserId, n, w, t, h) { success, error ->
                            if (!isAdded) return@updateProfile
                            Toast.makeText(requireContext(), if (success) getString(R.string.profile_saved) else error ?: getString(R.string.profile_save_error), Toast.LENGTH_SHORT).show()
                            if (success) dialog.dismiss()
                        }
                    }
                }
                dialog.show()
            }
    }

    private fun onBackFragment() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    launchDashboardFragment()
                }
            })
    }

    private fun deleteAccount(alertDialog: AlertDialog.Builder) {
        binding.textViewDeleteProfile.setOnClickListener {
            alertDialog.setTitle(R.string.warning)
            alertDialog.setIcon(R.drawable.ic_warning)
            alertDialog.setMessage(R.string.war_delete)
            alertDialog.setPositiveButton(R.string.delete) { dialog, which ->
                userIdSharedPreferences.edit().clear().apply()
                dialog.dismiss()
                viewModel.deleteUser(currentUserId)
                launchLoginFragment()
            }
            alertDialog.setNegativeButton(R.string.cancel) { dialog, which ->
                dialog.dismiss()
            }
            alertDialog.show()
        }
    }

    private fun logOutAccount(alertDialog: AlertDialog.Builder) {
        binding.buttonOutput.setOnClickListener {
            alertDialog.setTitle(R.string.warning)
            alertDialog.setIcon(R.drawable.ic_warning)
            alertDialog.setMessage(R.string.war_log_out)
            alertDialog.setPositiveButton(R.string.output) { dialog, which ->
                userIdSharedPreferences.edit().clear().apply()
                dialog.dismiss()
                viewModel.signOut()
                launchLoginFragment()
            }
            alertDialog.setNegativeButton(R.string.cancel) { dialog, which ->
                dialog.dismiss()
            }
            alertDialog.show()
        }
    }

    private fun userInfoObserver() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.userInfo.collect { userInfo ->
                    when (val state = userInfo) {
                        is Resource.Loading -> {
                            Log.d("Account user", "Loading: $state")
                            binding.constraintLayout.visibility = View.GONE
                            binding.materialCardView.visibility = View.GONE
                            binding.progressBar.visibility = View.VISIBLE
                        }

                        is Resource.Error -> {
                            Log.d("Account user", "Error: $state")
                            binding.constraintLayout.visibility = View.GONE
                            binding.materialCardView.visibility = View.GONE
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                            userIdSharedPreferences.edit().clear().apply()
                            viewModel.signOut()
                            launchLoginFragment()
                        }

                        is Resource.Success -> {
                            Log.d("Account user", "Success: $state")
                            binding.constraintLayout.visibility = View.VISIBLE
                            binding.materialCardView.visibility = View.VISIBLE
                            binding.progressBar.visibility = View.GONE
                            binding.textName.text = state.data.nickname
                            binding.textDate.text = ru.nedumayy.fitnesstrainer.app.utils.normalizeBirthDate(state.data.dateOfBirth)
                            binding.textWeight.text = ru.nedumayy.fitnesstrainer.app.utils.normalizeWeight(state.data.weight)
                            binding.textTargetWeight.text = ru.nedumayy.fitnesstrainer.app.utils.normalizeWeight(state.data.targetWeight)
                            binding.textHeight.text = ru.nedumayy.fitnesstrainer.app.utils.normalizeHeight(state.data.height)
                            binding.textEmail.text = state.data.email
                            if (state.data.gender) {
                                binding.imageViewUser.setImageResource(R.drawable.avatar_male)
                            } else {
                                binding.imageViewUser.setImageResource(R.drawable.avatar_female)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun launchLoginFragment() {
        findNavController().navigate(R.id.action_settingsFragment_to_loginFragment)
    }

    private fun launchDashboardFragment() {
        findNavController().navigate(R.id.action_settingsFragment_to_dashboardFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val TAG = "SettingsFragment"
    }

}
