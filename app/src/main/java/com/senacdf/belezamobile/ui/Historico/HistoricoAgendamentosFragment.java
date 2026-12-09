package com.senacdf.belezamobile.ui.Historico;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.senacdf.belezamobile.Agendamento.AgendamentoDetailActivity;
import com.senacdf.belezamobile.config.ConexaoMySQL;
import com.senacdf.belezamobile.databinding.FragmentHistoricoAgendamentosBinding;
import com.senacdf.belezamobile.databinding.ItemAgendamentoBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class HistoricoAgendamentosFragment extends Fragment {

    private FragmentHistoricoAgendamentosBinding binding;
    private List<Agendamento> agendamentos = new ArrayList<>();
    private AgendamentoAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHistoricoAgendamentosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new AgendamentoAdapter(agendamentos);
        binding.rvHistory.setAdapter(adapter);

        binding.swipeRefreshHistory.setOnRefreshListener(() -> carregarHistorico(true));
    }

    @Override
    public void onResume() {
        super.onResume();
        carregarHistorico(false);
    }

    private void mostrarCarregamento(boolean carregando) {
        if (binding != null && binding.progressBarHistory != null) {
            if (!binding.swipeRefreshHistory.isRefreshing()) {
                binding.progressBarHistory.setVisibility(carregando ? View.VISIBLE : View.GONE);
            }
        }
    }

    private void carregarHistorico(boolean forceReload) {
        if (!forceReload && !agendamentos.isEmpty()) {
            return;
        }

        mostrarCarregamento(true);
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Agendamento> tempAgendamentos = new ArrayList<>();
            if (!isAdded() || getActivity() == null) return;

            SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
            int idUsuario = preferences.getInt("id_usuario", -1);

            if (idUsuario != -1) {
                Connection conexao = ConexaoMySQL.conectar();
                if (conexao != null) {
                    String sql = "SELECT a.id_agendamento, p.nome_produto, u.nome_unidade, d.data_disponibilidade, d.hora_inicio, a.situacao " +
                            "FROM agendamento a " +
                            "JOIN disponibilidade d ON a.id_disponibilidade = d.id_disponibilidade " +
                            "JOIN produto_unidade pu ON d.id_produto_unidade = pu.id_produto_unidade " +
                            "JOIN produto p ON pu.id_produto = p.id_produto " +
                            "JOIN unidade u ON pu.id_unidade = u.id_unidade " +
                            "JOIN modelo m ON a.id_modelo = m.id_modelo " +
                            "WHERE m.id_usuario = ? " +
                            "ORDER BY d.data_disponibilidade DESC, d.hora_inicio DESC";
                    try {
                        PreparedStatement ps = conexao.prepareStatement(sql);
                        ps.setInt(1, idUsuario);
                        ResultSet rs = ps.executeQuery();

                        while (rs.next()) {
                            tempAgendamentos.add(new Agendamento(
                                    rs.getInt(1),
                                    rs.getString(2), // nome_produto
                                    rs.getString(3), // nome_unidade
                                    rs.getString(4), // data
                                    rs.getString(5), // hora
                                    rs.getString(6)  // situacao
                            ));
                        }

                        rs.close(); ps.close();
                        ConexaoMySQL.fecharConexao(conexao);
                    } catch (SQLException e) {
                        if (isAdded() && getActivity() != null) {
                            requireActivity().runOnUiThread(() ->
                                Toast.makeText(requireContext(), "Erro: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                            );
                        }
                    }
                }
            }

            if (isAdded() && getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    if (binding != null) {
                        mostrarCarregamento(false);
                        if (binding.swipeRefreshHistory != null) {
                            binding.swipeRefreshHistory.setRefreshing(false);
                        }
                        agendamentos.clear();
                        agendamentos.addAll(tempAgendamentos);
                        adapter.notifyDataSetChanged();
                        binding.tvNoHistory.setVisibility(agendamentos.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                });
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    class AgendamentoAdapter extends RecyclerView.Adapter<AgendamentoAdapter.ViewHolder> {
        private List<Agendamento> list;

        public AgendamentoAdapter(List<Agendamento> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemAgendamentoBinding itemBinding = ItemAgendamentoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Agendamento item = list.get(position);
            holder.binding.tvHistoryServiceName.setText(item.getServicoNome());
            holder.binding.tvHistoryUnitName.setText(item.getTipoPratica());
            holder.binding.tvHistoryDateTime.setText(item.getData() + " às " + item.getHorario());
            holder.binding.tvHistoryStatus.setText(item.getStatus());

            // Lógica de Cores Dinâmicas para o Status
            int color;
            switch (item.getStatus().toLowerCase()) {
                case "concluído":
                case "concluido":
                    color = Color.parseColor("#4CAF50"); // Verde
                    break;
                case "cancelado":
                    color = Color.parseColor("#F44336"); // Vermelho
                    break;
                default: // Pendente
                    color = Color.parseColor("#FF9800"); // Laranja
                    break;
            }
            holder.binding.tvHistoryStatus.setBackgroundTintList(ColorStateList.valueOf(color));

            // Navegar para os detalhes/edição do agendamento
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), AgendamentoDetailActivity.class);
                intent.putExtra("id_agendamento", item.getIdAgendamento());
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ItemAgendamentoBinding binding;
            public ViewHolder(ItemAgendamentoBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}