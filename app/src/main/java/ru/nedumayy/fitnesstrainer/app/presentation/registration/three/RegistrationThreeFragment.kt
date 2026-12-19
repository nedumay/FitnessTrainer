package ru.nedumayy.fitnesstrainer.app.presentation.registration.three

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ru.nedumayy.fitnesstrainer.R
import ru.nedumayy.fitnesstrainer.app.common.DATE_OF_BIRTH_KEY
import ru.nedumayy.fitnesstrainer.app.common.GENDER_KEY
import ru.nedumayy.fitnesstrainer.app.common.HEIGHT_KEY
import ru.nedumayy.fitnesstrainer.app.common.LAST_NAME_KEY
import ru.nedumayy.fitnesstrainer.app.common.NAME_KEY
import ru.nedumayy.fitnesstrainer.app.common.TARGET_WEIGHT_KEY
import ru.nedumayy.fitnesstrainer.app.common.WEIGHT_KEY
import ru.nedumayy.fitnesstrainer.app.presentation.app.App
import ru.nedumayy.fitnesstrainer.app.utils.normalizeHeightValue
import ru.nedumayy.fitnesstrainer.app.utils.normalizeWeightValue
import ru.nedumayy.fitnesstrainer.databinding.FragmentRegistrationThreeBinding


class RegistrationThreeFragment : Fragment() {

    private var _binding: FragmentRegistrationThreeBinding? = null
    private val binding: FragmentRegistrationThreeBinding
        get() = _binding ?: throw RuntimeException("FragmentRegistrationThreeBinding == null")

    private var name: String? = null
    private var lastName: String? = null
    private var date: String? = null
    private var gender: Boolean? = null
    private var sufWeight: String = ""
    private var sufHeight: String = ""

    private var height: String = ""
    private var weight: String = ""
    private var targetWeight: String = ""


    override fun onAttach(context: Context) {
        super.onAttach(context)
        (context.applicationContext as App).component.inject(this@RegistrationThreeFragment)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            name = it.getString(NAME_KEY)
            lastName = it.getString(LAST_NAME_KEY)
            date = it.getString(DATE_OF_BIRTH_KEY)
            gender = it.getBoolean(GENDER_KEY)
            height = it.getString(HEIGHT_KEY)?.let(::normalizeHeightValue) ?: ""
            weight = it.getString(WEIGHT_KEY)?.let(::normalizeWeightValue) ?: ""
            targetWeight = it.getString(TARGET_WEIGHT_KEY)?.let(::normalizeWeightValue) ?: ""
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegistrationThreeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (name == null || lastName == null || date == null || gender == null) {
            launchRegistrationTwoFragment(name, lastName, date, gender)
        }
        defaultInitEditView()
    }

    private fun defaultInitEditView() {
        sufWeight = resources.getString(R.string.kg)
        sufHeight = resources.getString(R.string.sm)
        binding.editTextHeight.setText(height)
        binding.editTextWeight.setText(weight)
        binding.editTextTarget.setText(targetWeight)
    }

    override fun onResume() {
        super.onResume()

        enabledButton()
        binding.buttonNextRegistration.setOnClickListener {
            if (!validateMeasurements()) return@setOnClickListener
            height = binding.editTextHeight.text?.trim().toString() + sufHeight
            weight = binding.editTextWeight.text?.trim().toString() + sufWeight
            targetWeight = binding.editTextTarget.text?.trim().toString() + sufWeight
            launchRegistrationFourFragment(
                height,
                weight,
                targetWeight,
                name,
                lastName,
                date,
                gender ?: false
            )
        }

        binding.imageButtonArrowBack.setOnClickListener {
            launchRegistrationTwoFragment(name, lastName, date, gender)
        }

        onBackFragment()
    }

    private fun onBackFragment() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    launchRegistrationTwoFragment(name, lastName, date, gender)
                }
            })
    }

    private fun launchRegistrationTwoFragment(
        name: String?,
        lastName: String?,
        date: String?,
        gender: Boolean?
    ) {
        val bundle = Bundle()
        bundle.putString(NAME_KEY, name)
        bundle.putString(LAST_NAME_KEY, lastName)
        bundle.putString(DATE_OF_BIRTH_KEY, date)
        bundle.putBoolean(GENDER_KEY, gender ?: false)
        findNavController().navigate(
            R.id.action_registrationThreeFragment_to_registrationTwoFragment,
            bundle
        )
    }

    private fun launchRegistrationFourFragment(
        height: String?,
        weight: String?,
        targetWeight: String?,
        name: String?,
        lastName: String?,
        date: String?,
        gender: Boolean
    ) {
        val bundle = Bundle()
        bundle.putString(NAME_KEY, name)
        bundle.putString(LAST_NAME_KEY, lastName)
        bundle.putString(DATE_OF_BIRTH_KEY, date)
        bundle.putBoolean(GENDER_KEY, gender)
        bundle.putString(HEIGHT_KEY, height)
        bundle.putString(WEIGHT_KEY, weight)
        bundle.putString(TARGET_WEIGHT_KEY, targetWeight)
        findNavController().navigate(
            R.id.action_registrationThreeFragment_to_registrationFourFragment,
            bundle
        )

    }

    private fun enabledButton() {
        val fields = listOf(binding.editTextHeight, binding.editTextWeight, binding.editTextTarget)
        fields.forEach { field ->
            field.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: Editable?) {
                    binding.buttonNextRegistration.isEnabled = fields.all { it.text?.isNotBlank() == true }
                    clearMeasurementErrors()
                }
            })
        }
        binding.buttonNextRegistration.isEnabled = fields.all { it.text?.isNotBlank() == true }
    }

    private fun validateMeasurements(): Boolean {
        val height = binding.editTextHeight.text?.toString()?.replace(',', '.')?.toDoubleOrNull()
        val weight = binding.editTextWeight.text?.toString()?.replace(',', '.')?.toDoubleOrNull()
        val target = binding.editTextTarget.text?.toString()?.replace(',', '.')?.toDoubleOrNull()
        binding.tilHeight.error = if (height == null || height !in MIN_HEIGHT_CM..MAX_HEIGHT_CM) getString(R.string.height_range_error) else null
        binding.tilWeight.error = if (weight == null || weight !in MIN_WEIGHT_KG..MAX_WEIGHT_KG) getString(R.string.weight_range_error) else null
        binding.tilTarget.error = if (target == null || target !in MIN_WEIGHT_KG..MAX_WEIGHT_KG) getString(R.string.target_weight_range_error) else null
        return binding.tilHeight.error == null && binding.tilWeight.error == null && binding.tilTarget.error == null
    }

    private fun clearMeasurementErrors() {
        binding.tilHeight.error = null
        binding.tilWeight.error = null
        binding.tilTarget.error = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val TAG = "RegistrationThreeFragment"
        private const val MIN_HEIGHT_CM = 100.0
        private const val MAX_HEIGHT_CM = 250.0
        private const val MIN_WEIGHT_KG = 25.0
        private const val MAX_WEIGHT_KG = 300.0
    }


}
