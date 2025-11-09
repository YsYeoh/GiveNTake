package com.example.giventake

import android.os.Bundle
import android.util.Log
import android.view.*
import androidx.fragment.app.Fragment
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.NavigationUI
import com.example.giventake.databinding.FragmentHomeBinding
import com.example.giventake.databinding.FragmentLoginBinding
import com.google.android.material.navigation.NavigationView
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding = DataBindingUtil.inflate<FragmentHomeBinding>(inflater,
            R.layout.fragment_home,container,false)

        setHasOptionsMenu(true)

        val email = requireArguments().getString("email").toString()
        binding.textView1.text = email

        val accountId = requireArguments().getString("id").toString()

        binding.btnTaker.setOnClickListener { view: View ->
            val bundle = Bundle()
            bundle.putString("accountId", accountId)
            view.findNavController().navigate(R.id.action_homeFragment_to_takeActivity, bundle)
        }

        binding.btnGiver.setOnClickListener { view: View ->
            val bundle = Bundle()
            bundle.putString("accountId", accountId)
            view.findNavController().navigate(R.id.action_homeFragment_to_giveActivity, bundle)
        }

        return binding.root
    }


    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        menu.findItem(R.id.nav_back).setVisible(false)
        menu.findItem(R.id.nav_giverHome).setVisible(false)
        menu.findItem(R.id.nav_takerHome).setVisible(false)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.nav_profile -> {
                val bundle = Bundle()
                bundle.putString("email", this.requireArguments().getString("email").toString())
                this.findNavController().navigate(R.id.action_homeFragment_to_profileFragment, bundle)
            }
            R.id.nav_changePassword -> {
                val bundle = Bundle()
                bundle.putString("email", this.requireArguments().getString("email").toString())
                this.findNavController().navigate(R.id.action_homeFragment_to_changePasswordFragment, bundle)
            }
            R.id.nav_logout -> {
                this.findNavController().popBackStack()
            }
        }
        return super.onOptionsItemSelected(item)
    }


}