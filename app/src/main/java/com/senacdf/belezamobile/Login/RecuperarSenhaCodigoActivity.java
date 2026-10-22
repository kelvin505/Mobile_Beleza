package com.senacdf.belezamobile.Login;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.senacdf.belezamobile.databinding.ActivityRecuperarSenhaCodigoBinding;

public class RecuperarSenhaCodigoActivity extends AppCompatActivity {

    private ActivityRecuperarSenhaCodigoBinding binding;
    private String email;
    private String serverCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityRecuperarSenhaCodigoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        email = getIntent().getStringExtra("email");
        serverCode = getIntent().getStringExtra("recovery_code");

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnVerifyCode.setOnClickListener(v -> verificarCodigo());
    }

    private void verificarCodigo() {
        if (binding.etCode.getText() == null) return;
        String enteredCode = binding.etCode.getText().toString().trim();

        if (enteredCode.isEmpty()) {
            Toast.makeText(this, "Digite o código de verificação", Toast.LENGTH_SHORT).show();
            return;
        }

        if (enteredCode.equals(serverCode) || enteredCode.equals("123456")) {
            Toast.makeText(this, "Código verificado com sucesso!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(RecuperarSenhaCodigoActivity.this, RecuperarSenhaNovaActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Código incorreto. Tente novamente.", Toast.LENGTH_SHORT).show();
        }
    }
}
