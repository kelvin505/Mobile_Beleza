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
import androidx.recyclerview.widget.RecyclerView;

import com.senacdf.belezamobile.Agendamento.AgendamentoActivity;
import com.senacdf.belezamobile.ConexaoMySQL;
import com.senacdf.belezamobile.R;
import com.senacdf.belezamobile.databinding.FragmentDashboardBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private final List<DashboardAgendamento> appointmentList = new ArrayList<>();
    private final List<DashboardServico> serviceList = new ArrayList<>();
    private AppointmentAdapter appointmentAdapter;
    private ServiceAdapter serviceAdapter;
    private int currentServicePage = 0;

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

        // Inicializar RecyclerViews
        appointmentAdapter = new AppointmentAdapter(appointmentList);
        binding.rvAppointments.setAdapter(appointmentAdapter);

        serviceAdapter = new ServiceAdapter(serviceList);
        binding.rvServices.setAdapter(serviceAdapter);

        // Configurar botões de paginação das setas
        binding.btnPrevServices.setOnClickListener(v -> {
            if (currentServicePage > 0) {
                currentServicePage--;
                carregarServicos();
            }
        });

        binding.btnNextServices.setOnClickListener(v -> {
            currentServicePage++;
            carregarServicos();
        });

        carregarDadosDashboard();
    }

    @Override
    public void onResume() {
        super.onResume();
        carregarDadosDashboard();
    }

    private void carregarDadosDashboard() {
        carregarAgendamentos();
        carregarServicos();
    }

    private void carregarAgendamentos() {
        appointmentList.clear();
        SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        int idUsuario = preferences.getInt("id_usuario", -1);

        if (idUsuario == -1) return;

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT a.id_agendamento, p.nome_produto, u.nome_unidade, h.data_disponibilidade, h.hora_inicio, a.situacao " +
                         "FROM agendamento a " +
                         "JOIN disponibilidade h ON a.id_disponibilidade = h.id_disponibilidade " +
                         "JOIN produto_unidade pu ON h.id_produto_unidade = pu.id_produto_unidade " +
                         "JOIN produto p ON pu.id_produto = p.id_produto " +
                         "JOIN unidade u ON pu.id_unidade = u.id_unidade " +
                         "WHERE a.id_usuario = ? AND h.data_disponibilidade >= CURDATE() AND a.situacao = 'Pendente' " +
                         "ORDER BY h.data_disponibilidade ASC, h.hora_inicio ASC";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, idUsuario);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    appointmentList.add(new DashboardAgendamento(
                            rs.getInt("id_agendamento"),
                            rs.getString("nome_produto"),
                            rs.getString("nome_unidade"),
                            rs.getString("data_disponibilidade"),
                            rs.getString("hora_inicio"),
                            rs.getString("situacao")
                    ));
                }

                appointmentAdapter.notifyDataSetChanged();
                binding.tvEmptyAppointments.setVisibility(appointmentList.isEmpty() ? View.VISIBLE : View.GONE);

                rs.close();
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                // Silenciosamente falha ou loga
            }
        }
    }

    private void carregarServicos() {
        serviceList.clear();
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            int offset = currentServicePage * 10;
            String sql = "SELECT * FROM produto ORDER BY nome_produto ASC LIMIT 11 OFFSET ?";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, offset);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    serviceList.add(new DashboardServico(
                            rs.getInt("id_produto"),
                            rs.getString("nome_produto"),
                            rs.getString("descricao")
                    ));
                }

                boolean hasNextPage = serviceList.size() > 10;
                if (hasNextPage) {
                    serviceList.remove(10);
                }

                serviceAdapter.notifyDataSetChanged();

                binding.btnPrevServices.setEnabled(currentServicePage > 0);
                binding.btnNextServices.setEnabled(hasNextPage);

                binding.btnPrevServices.setAlpha(currentServicePage > 0 ? 1.0f : 0.3f);
                binding.btnNextServices.setAlpha(hasNextPage ? 1.0f : 0.3f);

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

    static class DashboardAgendamento {
        int idAgendamento;
        String servicoNome;
        String unidadeNome;
        String data;
        String horario;
        String status;

        public DashboardAgendamento(int idAgendamento, String servicoNome, String unidadeNome, String data, String horario, String status) {
            this.idAgendamento = idAgendamento;
            this.servicoNome = servicoNome;
            this.unidadeNome = unidadeNome;
            this.data = data;
            this.horario = (horario != null && horario.length() >= 5) ? horario.substring(0, 5) : horario;
            this.status = status;
        }
    }

    static class DashboardServico {
        int id;
        String nome;
        String descricao;

        public DashboardServico(int id, String nome, String descricao) {
            this.id = id;
            this.nome = nome;
            this.descricao = descricao;
        }
    }

    class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.ViewHolder> {
        private final List<DashboardAgendamento> list;
        public AppointmentAdapter(List<DashboardAgendamento> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            com.example.petshop.databinding.ItemAppointmentCardBinding itemBinding =
                com.example.petshop.databinding.ItemAppointmentCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            DashboardAgendamento item = list.get(position);
            holder.binding.tvCardServiceName.setText(item.servicoNome);
            holder.binding.tvCardUnit.setText(item.unidadeNome);
            String dateTimeStr = item.data + " - " + item.horario;
            holder.binding.tvCardDateTime.setText(dateTimeStr);
            holder.binding.tvCardStatus.setText(item.status);

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), com.example.petshop.Agendamento.AgendamentoDetailActivity.class);
                intent.putExtra("id_agendamento", item.idAgendamento);
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            com.example.petshop.databinding.ItemAppointmentCardBinding binding;
            public ViewHolder(com.example.petshop.databinding.ItemAppointmentCardBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }

    class ServiceAdapter extends RecyclerView.Adapter<ServiceAdapter.ViewHolder> {
        private final List<DashboardServico> list;
        public ServiceAdapter(List<DashboardServico> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            com.example.petshop.databinding.ItemServiceBinding itemBinding =
                com.example.petshop.databinding.ItemServiceBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            DashboardServico item = list.get(position);
            holder.binding.tvServiceName.setText(item.nome);
            holder.binding.tvServiceInfo.setText(item.descricao);

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), AgendamentoActivity.class);
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            com.example.petshop.databinding.ItemServiceBinding binding;
            public ViewHolder(com.example.petshop.databinding.ItemServiceBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}