package com.example.petshop.ui.Services;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.petshop.ConexaoMySQL;
import com.example.petshop.databinding.FragmentServicesBinding;
import com.example.petshop.databinding.ItemServiceBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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

        carregarServicos();
    }

    @Override
    public void onResume() {
        super.onResume();
        carregarServicos();
    }

    private void carregarServicos() {
        serviceList.clear();
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT * FROM produto ORDER BY nome_produto ASC";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    serviceList.add(new Servico(
                            rs.getInt("id_produto"),
                            rs.getString("nome_produto"),
                            rs.getString("descricao")
                    ));
                }

                adapter.notifyDataSetChanged();
                binding.tvNoServices.setVisibility(serviceList.isEmpty() ? View.VISIBLE : View.GONE);

                rs.close(); ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(requireContext(), "Erro ao carregar serviços", Toast.LENGTH_SHORT).show();
            }
        }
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

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Servico s = list.get(position);
            holder.binding.tvServiceName.setText(s.getNome());
            holder.binding.tvServiceInfo.setText(s.getDescricao());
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