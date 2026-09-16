package com.senacdf.belezamobile.ui.Dashboard;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.senacdf.belezamobile.Agendamento.AgendamentoActivity;
import com.senacdf.belezamobile.config.ConexaoMySQL;
import com.senacdf.belezamobile.R;
import com.senacdf.belezamobile.databinding.FragmentDashboardBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Recuperar nome do usuário
        SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String nome = preferences.getString("nome_usuario", "Usuário");

        // Atualizar saudação
        String saudacao = "Olá, " + nome + "!";
        binding.tvWelcome.setText(saudacao);

        // Cliques nos Cards
        binding.cardSchedule.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AgendamentoActivity.class);
            startActivity(intent);
        });

        binding.cardServices.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.nav_services);
        });

        carregarProximoAgendamento();
    }

    @Override
    public void onResume() {
        super.onResume();
        carregarProximoAgendamento();
    }

    private void carregarProximoAgendamento() {
        SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        int idUsuario = preferences.getInt("id_usuario", -1);

        if (idUsuario == -1) return;

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT a.*, p.nome_produto, h.hora_inicio " +
                         "FROM agendamento a " +
                         "JOIN disponibilidade h ON a.id_disponibilidade = h.id_disponibilidade " +
                         "JOIN produto_unidade pu ON h.id_produto_unidade = pu.id_produto_unidade " +
                         "JOIN produto p ON pu.id_produto = p.id_produto " +
                         "WHERE a.id_usuario = ? AND h.data_disponibilidade >= CURDATE() AND a.situacao = 'Pendente' " +
                         "ORDER BY h.data_disponibilidade ASC, h.hora_inicio ASC LIMIT 1";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, idUsuario);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    String textoHorario = rs.getString("hora_inicio");
                    if (textoHorario != null && textoHorario.length() >= 5) {
                        textoHorario = textoHorario.substring(0, 5);
                    }

                    String info = rs.getString("nome_produto") + " às " + textoHorario;
                    binding.tvNextAppointmentInfo.setText(info);
                } else {
                    binding.tvNextAppointmentInfo.setText(R.string.no_appointments);
                }

                rs.close();
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                // Silenciosamente falha ou loga
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}