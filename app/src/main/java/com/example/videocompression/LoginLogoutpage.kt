package com.example.videocompression

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.videocompression.databinding.ActivityLoginLogoutpageBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.database

class LoginLogoutpage : AppCompatActivity() {
    private lateinit var binding: ActivityLoginLogoutpageBinding
    private lateinit var auth:FirebaseAuth
    private lateinit var database:DatabaseReference
    private lateinit var googleSignInClient: GoogleSignInClient
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val googleSignInOptions = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id)).requestEmail().build()
binding = ActivityLoginLogoutpageBinding.inflate(layoutInflater)

        binding.signupbut.setOnClickListener {
            val intent = Intent(this,SignupPage::class.java)
            startActivity(intent)
        }
        auth = FirebaseAuth.getInstance()
        database = Firebase.database.reference
        googleSignInClient = GoogleSignIn.getClient(this,googleSignInOptions)
        binding.googlebutton.setOnClickListener {
            val signin = googleSignInClient.signInIntent
            launcer.launch(signin)
        }
        binding.loginbut.setOnClickListener {
            val email = binding.enteremail.text.toString().trim()
            val password = binding.enterpassword.text.toString().trim()
            if(email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter All The Details", Toast.LENGTH_SHORT).show()
            } else {
                auth.signInWithEmailAndPassword(email,password) .addOnCompleteListener { task->
                    if(task.isSuccessful) {
                        Toast.makeText(this, "Login Successsfull", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this,MainActivity::class.java)
                        startActivity(intent)
                    } else {
                        Toast.makeText(this, "Login Failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    private val launcer = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        Log.d("GOOGLE_FLOW", "Activity result received")
        Toast.makeText(this, "Result Received", Toast.LENGTH_SHORT).show()

        if (result.resultCode == Activity.RESULT_OK) {
            Log.d("GOOGLE_FLOW", "Result OK")
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                Log.d("GOOGLE_FLOW", "Got Google account: ${account.email}")
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)

                auth.signInWithCredential(credential).addOnCompleteListener { authTask ->
                    if (authTask.isSuccessful) {
                        Log.d("GOOGLE_FLOW", "Firebase Sign-In successful")
                        Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    } else {
                        Log.e("GOOGLE_FLOW", "Firebase Sign-In FAILED", authTask.exception)
                        Toast.makeText(this, "Firebase Sign-In Failed", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: ApiException) {
                Log.e("GOOGLE_FLOW", "Google Sign-In Failed", e)
                Toast.makeText(this, "Google Sign-In Failed", Toast.LENGTH_SHORT).show()
            }
        } else {
            Log.e("GOOGLE_FLOW", "Google Sign-In canceled or failed")
            Toast.makeText(this, "Sign-In Cancelled", Toast.LENGTH_SHORT).show()
        }
    }
    override fun onStart() {
        super.onStart()
        val currentuser = auth.currentUser
        if (currentuser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}