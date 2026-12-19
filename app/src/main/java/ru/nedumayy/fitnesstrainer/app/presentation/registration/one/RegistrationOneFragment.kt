package ru.nedumayy.fitnesstrainer.app.presentation.registration.one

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
import ru.nedumayy.fitnesstrainer.app.common.LAST_NAME_KEY
import ru.nedumayy.fitnesstrainer.app.common.NAME_KEY
import ru.nedumayy.fitnesstrainer.app.presentation.app.App
import ru.nedumayy.fitnesstrainer.app.utils.DataMask
import ru.nedumayy.fitnesstrainer.app.utils.normalizeBirthDate
import ru.nedumayy.fitnesstrainer.app.utils.isValidBirthDate
import ru.nedumayy.fitnesstrainer.databinding.FragmentRegistrationOneBinding

class RegistrationOneFragment : Fragment() {

    private var _binding: FragmentRegistrationOneBinding? = null
    private val binding: FragmentRegistrationOneBinding
        get() = _binding ?: throw RuntimeException("FragmentRegistrationOneBinding == null")

    private val dataMask by lazy { DataMask() }

    private var getName: String? = null
    private var getDateOfBirth: String? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        (context.applicationContext as App).component.inject(this@RegistrationOneFragment)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        arguments?.let {
            getName = it.getString(NAME_KEY) ?: ""
            getDateOfBirth = it.getString(DATE_OF_BIRTH_KEY) ?: ""
        }
        _binding = FragmentRegistrationOneBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        defaultInitEditView()
        binding.editDateOfBirth.addTextChangedListener(dataMask)

    }

    override fun onResume() {
        super.onResume()

        enabledButton()
        binding.buttonNextRegistration.setOnClickListener {
            val name = binding.editTextNameRegistration.text?.trim().toString()
            val dateOfBirth = binding.editDateOfBirth.text?.trim().toString()
            if (!isValidBirthDate(dateOfBirth)) {
                binding.editDateOfBirth.error = getString(R.string.invalid_birth_date)
                return@setOnClickListener
            }
            launchTwoFragment(name, "", dateOfBirth)
        }

        binding.imageButtonArrowBack.setOnClickListener {
            launchLoginFragment()
        }

        onBackFragment()
    }

    private fun defaultInitEditView() {
        binding.editTextNameRegistration.setText(getName)
        binding.editDateOfBirth.setText(getDateOfBirth?.let(::normalizeBirthDate))
    }

    private fun onBackFragment() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    launchLoginFragment()
                }
            })
    }

    private fun launchLoginFragment() {
        findNavController().navigate(R.id.action_registrationOneFragment_to_loginFragment)
    }

    private fun launchTwoFragment(name: String, lastName: String, dateOfBirth: String) {
        val bundle = Bundle()
        bundle.putString(NAME_KEY, name)
        bundle.putString(LAST_NAME_KEY, lastName)
        bundle.putString(DATE_OF_BIRTH_KEY, dateOfBirth)
        findNavController().navigate(
            R.id.action_registrationOneFragment_to_registrationTwoFragment,
            bundle
        )
    }


    private fun enabledButton() {
        if (getName?.trim()?.isNotEmpty() == true && getDateOfBirth?.trim()?.length == 10
        ) {
            binding.buttonNextRegistration.isEnabled = true
        } else {

            binding.editTextNameRegistration.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(p0: Editable?) {
                    binding.editDateOfBirth.error = null
                    binding.buttonNextRegistration.isEnabled =
                        ((binding.editTextNameRegistration.text?.length ?: 0) > 0
                                && (binding.editDateOfBirth.text?.length ?: 0) == 10)
                }

                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            })

            binding.editDateOfBirth.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
                override fun afterTextChanged(p0: Editable?) {
                    binding.editDateOfBirth.error = null
                    binding.buttonNextRegistration.isEnabled =
                        ((binding.editDateOfBirth.text?.length ?: 0) == 10
                                && (binding.editTextNameRegistration.text?.length ?: 0) > 0)
                }
            })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val TAG = "RegistrationOneFragment"
    }


}
