package com.example.giventake

import android.os.Bundle
import android.util.Log
import android.view.*
import androidx.fragment.app.Fragment
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import com.example.giventake.databinding.FragmentLoginBinding
import com.example.giventake.databinding.FragmentProfileBinding
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase


class ProfileFragment : Fragment() {
    private lateinit var binding: FragmentProfileBinding
    private var accountId: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding = DataBindingUtil.inflate<FragmentProfileBinding>(inflater,
            R.layout.fragment_profile,container,false)

        setHasOptionsMenu(true)

        val email = requireArguments().getString("email").toString()
        binding.textViewEmail.text = "Email: " + email

        loadDefaultValue(binding)

        binding.btnChange.setOnClickListener { view: View ->
            changeProfileDetail(binding, view)
        }

        return binding.root
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        menu.findItem(R.id.nav_profile).setVisible(false)
        menu.findItem(R.id.nav_takerHome).setVisible(false)
        menu.findItem(R.id.nav_giverHome).setVisible(false)
        menu.findItem(R.id.nav_changePassword).setVisible(false)
        menu.findItem(R.id.nav_logout).setVisible(false)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.nav_back -> {
                this.findNavController().popBackStack()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun loadDefaultValue(binding: FragmentProfileBinding){
        val db = Firebase.firestore

        db.collection("Account").whereEqualTo("email", requireArguments().getString("email").toString()).limit(1)
            .get()
            .addOnSuccessListener { result ->
                if(result.isEmpty){
                    this.findNavController().popBackStack()
                    Toast.makeText(context, "Some error Occur", Toast.LENGTH_LONG).show()
                }
                else{
                    for (document in result) {
                        accountId = document.id.toString()
                        binding.editTextPhone.setText(document.get("contact").toString())
                        binding.editTextTextPersonName.setText(document.get("name").toString())
                    }
                }

            }
            .addOnFailureListener { exception ->
                Log.e("Firestore", "Error Loading File: ${exception.toString()}");
            }
    }

    private fun changeProfileDetail(binding: FragmentProfileBinding, view: View){
        val db = Firebase.firestore
        val contact = binding.editTextPhone.text.toString()
        val name = binding.editTextTextPersonName.text.toString()

        val update = hashMapOf(
            "contact" to contact,
            "name" to name,
        )

        db.collection("Account")
            .document(accountId)
            .update(update as Map<String, Any>).addOnSuccessListener { documentReference ->
                Toast.makeText(context, "Update Successfully", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Some error occur, Please try again!", Toast.LENGTH_LONG).show()
            }
    }

}