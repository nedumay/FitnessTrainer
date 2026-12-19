package ru.nedumayy.fitnesstrainer.app.presentation.dashboard

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import ru.nedumayy.fitnesstrainer.R
import ru.nedumayy.fitnesstrainer.app.common.ADD_KEY
import ru.nedumayy.fitnesstrainer.app.common.EDIT_KEY
import ru.nedumayy.fitnesstrainer.app.common.MODE_KEY
import ru.nedumayy.fitnesstrainer.app.common.NOTIFICATION_ITEM_ID_KEY
import ru.nedumayy.fitnesstrainer.app.common.Resource
import ru.nedumayy.fitnesstrainer.app.common.USER_ID_KEY
import ru.nedumayy.fitnesstrainer.app.common.USER_SHARED_PREF_KEY
import ru.nedumayy.fitnesstrainer.app.domain.model.notification.NotificationDashboard
import ru.nedumayy.fitnesstrainer.app.presentation.app.App
import ru.nedumayy.fitnesstrainer.app.presentation.dashboard.adapters.NotificationAdapter
import ru.nedumayy.fitnesstrainer.app.presentation.factory.ViewModelFactory
import ru.nedumayy.fitnesstrainer.databinding.FragmentDashboardBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import javax.inject.Inject

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding: FragmentDashboardBinding
        get() = _binding ?: throw RuntimeException("FragmentDashboardBinding == null")

    @Inject
    lateinit var viewModelFactory: ViewModelFactory
    private val viewModel by lazy {
        ViewModelProvider(this, viewModelFactory)[DashboardViewModel::class.java]
    }

    private val notificationAdapter by lazy { NotificationAdapter() }

    private lateinit var currentUserId: String
    private lateinit var userIdSharedPreferences: SharedPreferences

    override fun onAttach(context: Context) {
        super.onAttach(context)
        (context.applicationContext as App).component.inject(this@DashboardFragment)
        getUserId()
    }

    private fun getUserId() {
        userIdSharedPreferences = requireActivity()
            .getSharedPreferences(
                USER_SHARED_PREF_KEY,
                AppCompatActivity.MODE_PRIVATE
            )
        currentUserId = userIdSharedPreferences.getString(USER_ID_KEY, null) ?: ""

        if (currentUserId.isEmpty()) {
            findNavController().navigate(R.id.action_dashboardFragment_to_loginFragment)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setOnClickListeners()
    }

    private fun setOnClickListeners() {
        binding.cardClickToStart.setOnClickListener {
            launchLevelFragment()
        }

        binding.cardMeditation.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_meditationFragment)
        }

        binding.addScheduleButton.setOnClickListener {
            launchAddNotificationFragment()
        }

        notificationAdapter.onNotificationClickListener = {
            launchEditNotificationFragment(it)
        }
    }

    private fun launchLevelFragment() {
        findNavController().navigate(R.id.action_dashboardFragment_to_levelFragment)
    }

    private fun launchAddNotificationFragment() {
        val bundle = Bundle()
        bundle.putString(MODE_KEY, ADD_KEY)
        findNavController().navigate(R.id.action_dashboardFragment_to_notificationFragment, bundle)
    }

    private fun launchEditNotificationFragment(it: NotificationDashboard) {
        val bundle = Bundle()
        bundle.putString(MODE_KEY, EDIT_KEY)
        bundle.putInt(NOTIFICATION_ITEM_ID_KEY, it.id)
        findNavController().navigate(R.id.action_dashboardFragment_to_notificationFragment, bundle)
    }

    override fun onResume() {
        super.onResume()
        appBarMenu()
        viewModel.authUser(currentUserId)
        setObserver()
    }

    private fun setObserver() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.firebaseUser.collect {
                when (it) {
                    is Resource.Loading -> {
                        Log.d("Account user", "Loading: $it")
                        binding.cardClickToStart.visibility = View.GONE
                        binding.cardMeditation.visibility = View.GONE
                        binding.notificationRecyclerView.visibility = View.GONE
                        binding.addScheduleButton.visibility = View.GONE
                        binding.progressBar.visibility = View.VISIBLE
                    }

                    is Resource.Success -> {
                        Log.d("Account user", "Success: $it")
                        binding.cardClickToStart.visibility = View.VISIBLE
                        binding.cardMeditation.visibility = View.VISIBLE
                        binding.notificationRecyclerView.visibility = View.VISIBLE
                        binding.addScheduleButton.visibility = View.VISIBLE
                        binding.progressBar.visibility = View.GONE
                    }

                    is Resource.Error -> {
                        Log.d("Account user", "Error: $it")
                        binding.cardClickToStart.visibility = View.GONE
                        binding.cardMeditation.visibility = View.GONE
                        binding.notificationRecyclerView.visibility = View.GONE
                        binding.addScheduleButton.visibility = View.GONE
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(context, it.message, Toast.LENGTH_SHORT).show()
                        launchLoginFragment()
                    }
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.notificationList.observe(viewLifecycleOwner) {
                binding.notificationRecyclerView.adapter = notificationAdapter
                notificationAdapter.submitList(it)
            }
        }
    }

    private fun launchLoginFragment() {
        userIdSharedPreferences.edit { clear() }
        findNavController().navigate(R.id.action_dashboardFragment_to_loginFragment)
    }

    private fun appBarMenu() {

        binding.appBarLayout.setOnClickListener { view ->
            Snackbar.make(view, "Replace with you own action", Snackbar.LENGTH_SHORT)
                .setAction("Action", null).show()
        }
        binding.topAppBar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.alerts -> {
                    Toast.makeText(requireContext(), "Alerts", Toast.LENGTH_SHORT).show()
                    true
                }

                R.id.settings -> {
                    launchSettingsFragment()
                    true
                }

                else -> false
            }
        }
    }

    private fun launchSettingsFragment() {
        findNavController().navigate(R.id.action_dashboardFragment_to_settingsFragment)
    }

    @Deprecated("Deprecated in Java")
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        inflater.inflate(R.menu.menu_dashboard, menu)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val TAG = "DashboardFragment"
    }

}
