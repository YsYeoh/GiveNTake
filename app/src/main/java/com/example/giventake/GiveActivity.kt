package com.example.giventake

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.style.BulletSpan
import android.util.AttributeSet
import android.util.Log
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.giventake.databinding.ActivityGiveBinding
import com.example.giventake.giveFragment.ApprovedFragment
import com.example.giventake.giveFragment.GiveFragment
import com.example.giventake.giveFragment.PendingFragment
import kotlinx.android.synthetic.main.activity_give.*

class GiveActivity : AppCompatActivity() {

    private val giveFragment = GiveFragment()
    private val pendingFragment = PendingFragment()
    private val approvedFragment = ApprovedFragment()
    private lateinit var binding: ActivityGiveBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView<ActivityGiveBinding>(this, R.layout.activity_give)

        val ownerId = intent.getStringExtra("accountId").toString()

        replaceFragment(giveFragment, ownerId)

        //Change page based on bottom navigation bar selection
        bottom_navigation.setOnItemSelectedListener {
            when(it.itemId){
                R.id.ic_give -> replaceFragment(giveFragment, ownerId)
                R.id.ic_pending -> replaceFragment(pendingFragment, ownerId)
                R.id.ic_approved -> replaceFragment(approvedFragment, ownerId)
            }
            true
        }
    }

    //Replace fragment page
    private fun replaceFragment(fragment: Fragment, ownerId: String){
        if(fragment!=null){
            val mBundle = Bundle()
            mBundle.putString("ownerID", ownerId)
            val transaction = supportFragmentManager.beginTransaction()
            fragment.arguments = mBundle
            transaction.replace(R.id.fragment_container, fragment)
            transaction.commit()
        }
    }


}

