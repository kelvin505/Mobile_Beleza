package com.senacdf.belezamobile.ui.Services;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.senacdf.belezamobile.config.ConexaoMySQL;
import com.senacdf.belezamobile.databinding.FragmentServicesBinding;
import com.senacdf.belezamobile.databinding.ItemServiceBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class ServicesFragment extends Fragment {

    private FragmentServicesBinding binding;
    private List<Servico> serviceList = new ArrayList<>();
    private ServicoAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentServicesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new ServicoAdapter(serviceList);
        binding.rvServices.setAdapter(adapter);

        // Ocultar botão de adicionar (Serviços são fixos pelo salão no dump SQL)
        binding.fabAddService.setVisibility(View.GONE);

        // Configurar botão de voltar
        binding.btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        // Configurar SwipeRefreshLayout
        binding.swipeRefreshServices.setOnRefreshListener(() -> carregarServicos(true));
    }

    @Override
    public void onResume() {
        super.onResume();
        carregarServicos(false);
    }

    private void mostrarCarregamento(boolean carregando) {
        if (binding != null && binding.progressBarServices != null) {
            if (!binding.swipeRefreshServices.isRefreshing()) {
                binding.progressBarServices.setVisibility(carregando ? View.VISIBLE : View.GONE);
            }
        }
    }

    private void carregarServicos(boolean forceReload) {
        if (!forceReload && !serviceList.isEmpty()) {
            return;
        }

        mostrarCarregamento(true);
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Servico> tempServiceList = new ArrayList<>();
            Connection conexao = ConexaoMySQL.conectar();
            if (conexao != null) {
                try {
                    String sql = "SELECT id_produto, nome_produto, descricao, imagem_anexo FROM produto ORDER BY nome_produto ASC";
                    PreparedStatement ps = conexao.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery();

                    List<Servico> produtosBrutos = new ArrayList<>();
                    java.util.Set<Integer> produtosComVagas = new java.util.HashSet<>();

                    while (rs.next()) {
                        produtosBrutos.add(new Servico(
                                rs.getInt("id_produto"),
                                rs.getString("nome_produto"),
                                rs.getString("descricao"),
                                rs.getString("imagem_anexo"),
                                false
                        ));
                    }
                    rs.close();
                    ps.close();

                    String sqlDisp = "SELECT pu.id_produto, d.total_vagas, IFNULL(a.ocupados, 0) as ocupados " +
                                     "FROM disponibilidade d " +
                                     "JOIN produto_unidade pu ON d.id_produto_unidade = pu.id_produto_unidade " +
                                     "LEFT JOIN (SELECT id_disponibilidade, COUNT(*) as ocupados FROM agendamento " +
                                     "WHERE situacao NOT IN ('Cancelado', 'Não Compareceu') GROUP BY id_disponibilidade) a " +
                                     "ON d.id_disponibilidade = a.id_disponibilidade";
                    PreparedStatement psDisp = conexao.prepareStatement(sqlDisp);
                    ResultSet rsDisp = psDisp.executeQuery();
                    while (rsDisp.next()) {
                        int idProd = rsDisp.getInt("id_produto");
                        int totalVagas = rsDisp.getInt("total_vagas");
                        boolean isVagasNull = rsDisp.wasNull();
                        int ocupados = rsDisp.getInt("ocupados");

                        if (isVagasNull || totalVagas <= 0 || (totalVagas - ocupados) > 0) {
                            produtosComVagas.add(idProd);
                        }
                    }
                    rsDisp.close();
                    psDisp.close();

                    for (Servico s : produtosBrutos) {
                        tempServiceList.add(new Servico(
                                s.getId(),
                                s.getNome(),
                                s.getDescricao(),
                                s.getImagemAnexo(),
                                produtosComVagas.contains(s.getId())
                        ));
                    }

                    ConexaoMySQL.fecharConexao(conexao);
                } catch (SQLException e) {
                    if (isAdded() && getActivity() != null) {
                        requireActivity().runOnUiThread(() -> 
                            Toast.makeText(requireContext(), "Erro ao carregar serviços", Toast.LENGTH_SHORT).show()
                        );
                    }
                }
            }

            if (isAdded() && getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    if (binding != null) {
                        mostrarCarregamento(false);
                        if (binding.swipeRefreshServices != null) {
                            binding.swipeRefreshServices.setRefreshing(false);
                        }
                        serviceList.clear();
                        serviceList.addAll(tempServiceList);
                        adapter.notifyDataSetChanged();
                        binding.tvNoServices.setVisibility(serviceList.isEmpty() ? View.VISIBLE : View.GONE);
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

    class ServicoAdapter extends RecyclerView.Adapter<ServicoAdapter.ViewHolder> {
        private List<Servico> list;
        public ServicoAdapter(List<Servico> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemServiceBinding itemBinding = ItemServiceBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(itemBinding);
        }

        private int obterIconeServico(String nome, String imagemAnexo) {
            String nomeLower = (nome != null) ? nome.toLowerCase() : "";
            if (nomeLower.contains("barba") || nomeLower.contains("cabelo") || nomeLower.contains("corte")) {
                return com.senacdf.belezamobile.R.drawable.ic_scissors;
            } else {
                return com.senacdf.belezamobile.R.drawable.ic_person;
            }
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Servico s = list.get(position);
            holder.binding.tvServiceName.setText(s.getNome());
            holder.binding.tvServiceInfo.setText(s.getDescricao());

            boolean disponivel = s.isDisponivel();
            holder.binding.tvAvailabilityBadge.setText(disponivel ? "Disponível" : "Indisponível");
            int badgeColor = disponivel ? android.graphics.Color.parseColor("#4CAF50") : android.graphics.Color.parseColor("#F44336");
            holder.binding.tvAvailabilityBadge.setBackgroundTintList(android.content.res.ColorStateList.valueOf(badgeColor));

            String imageUrl = s.getImagemAnexo();
            if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                com.bumptech.glide.Glide.with(holder.itemView.getContext())
                        .load(imageUrl)
                        .placeholder(com.senacdf.belezamobile.R.drawable.ic_scissors)
                        .error(com.senacdf.belezamobile.R.drawable.ic_scissors)
                        .centerCrop()
                        .into(holder.binding.ivServiceIcon);
            } else {
                holder.binding.ivServiceIcon.setImageResource(obterIconeServico(s.getNome(), s.getImagemAnexo()));
            }
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            ItemServiceBinding binding;
            public ViewHolder(ItemServiceBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}