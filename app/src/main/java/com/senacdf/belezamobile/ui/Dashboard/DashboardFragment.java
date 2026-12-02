package com.senacdf.belezamobile.ui.Dashboard;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.widget.PopupWindow;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.senacdf.belezamobile.Agendamento.AgendamentoActivity;
import com.senacdf.belezamobile.Agendamento.AgendamentoDetailActivity;
import com.senacdf.belezamobile.config.ConexaoMySQL;
import com.senacdf.belezamobile.R;
import com.senacdf.belezamobile.databinding.FragmentDashboardBinding;
import com.senacdf.belezamobile.databinding.ItemAppointmentCardBinding;
import com.senacdf.belezamobile.databinding.ItemServiceBinding;
import com.senacdf.belezamobile.databinding.ItemNotificationAppointmentBinding;
import com.senacdf.belezamobile.databinding.PopupNotificationBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private final List<DashboardAgendamento> appointmentList = new ArrayList<>();
    private final List<DashboardServico> serviceList = new ArrayList<>();
    private AppointmentAdapter appointmentAdapter;
    private ServiceAdapter serviceAdapter;
    private int currentServicePage = 0;
    private String selectedUnitName = "";
    private boolean isDataLoaded = false;
    private final List<String> cachedUnitNames = new ArrayList<>();
    private PopupWindow notificationPopup;
    private PopupNotificationBinding popupNotificationBinding;
    private final Handler reminderHandler = new Handler(Looper.getMainLooper());
    private final Runnable reminderTicker = new Runnable() {
        @Override public void run() {
            if (binding != null) {
                atualizarLembrete(appointmentList.isEmpty() ? null : appointmentList.get(0));
                reminderHandler.postDelayed(this, 60_000L);
            }
        }
    };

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

        binding.ibNotifications.setOnClickListener(v -> abrirNotificacao());

        serviceAdapter = new ServiceAdapter(serviceList);
        binding.rvServices.setAdapter(serviceAdapter);

        // Reconfigurar dropdown das unidades se já estiver em memória
        configurarDropdownUnidadesUI();

        // Configurar SwipeRefreshLayout (Arrastar para Baixo para Atualizar)
        binding.swipeRefreshDashboard.setOnRefreshListener(() -> carregarDadosDashboard(true));

        // Configurar botões de paginação das setas
        binding.btnPrevServices.setOnClickListener(v -> {
            if (currentServicePage > 0) {
                currentServicePage--;
                carregarServicosAsync();
            }
        });

        binding.btnNextServices.setOnClickListener(v -> {
            currentServicePage++;
            carregarServicosAsync();
        });
    }

    private void configurarDropdownUnidadesUI() {
        if (!isAdded() || getActivity() == null || binding == null || binding.actvUnit == null) return;
        if (cachedUnitNames.isEmpty()) return;

        if (selectedUnitName.isEmpty()) {
            selectedUnitName = cachedUnitNames.get(0);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, cachedUnitNames);
        binding.actvUnit.setAdapter(adapter);
        binding.actvUnit.setText(selectedUnitName, false);
        binding.actvUnit.setOnClickListener(v -> binding.actvUnit.showDropDown());
        binding.actvUnit.setOnItemClickListener((parent, view, position, id) -> {
            selectedUnitName = adapter.getItem(position);
            binding.actvUnit.setText(selectedUnitName, false);
            carregarServicosAsync();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        carregarDadosDashboard(false);
        reminderHandler.removeCallbacks(reminderTicker);
        reminderHandler.post(reminderTicker);
    }

    @Override
    public void onPause() {
        reminderHandler.removeCallbacks(reminderTicker);
        super.onPause();
    }

    private void mostrarCarregamento(boolean carregando) {
        if (binding != null && binding.progressBarDashboard != null) {
            // Só exibe a barra se não for a animação do SwipeRefreshLayout
            if (!binding.swipeRefreshDashboard.isRefreshing()) {
                binding.progressBarDashboard.setVisibility(carregando ? View.VISIBLE : View.GONE);
            }
        }
    }

    private void carregarDadosDashboard(boolean forceReload) {
        if (!forceReload && isDataLoaded && !serviceList.isEmpty()) {
            configurarDropdownUnidadesUI();
            return;
        }

        mostrarCarregamento(true);
        Executors.newSingleThreadExecutor().execute(() -> {
            carregarUnidadesDashboardInternal();
            carregarAgendamentosInternal();
            carregarServicosInternal();
            isDataLoaded = true;
            if (isAdded() && getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    mostrarCarregamento(false);
                    if (binding != null && binding.swipeRefreshDashboard != null) {
                        binding.swipeRefreshDashboard.setRefreshing(false);
                    }
                });
            }
        });
    }

    private void carregarServicosAsync() {
        mostrarCarregamento(true);
        Executors.newSingleThreadExecutor().execute(() -> {
            carregarServicosInternal();
            if (isAdded() && getActivity() != null) {
                requireActivity().runOnUiThread(() -> mostrarCarregamento(false));
            }
        });
    }

    private void carregarUnidadesDashboardInternal() {
        List<String> unitNames = new ArrayList<>();
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                PreparedStatement ps = conexao.prepareStatement("SELECT nome_unidade FROM unidade WHERE situacao = 'A' ORDER BY nome_unidade ASC");
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    unitNames.add(rs.getString("nome_unidade"));
                }
                rs.close();
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        if (unitNames.isEmpty()) {
            unitNames.add("Ceilândia");
            unitNames.add("Gama");
            unitNames.add("Plano Piloto");
            unitNames.add("Recanto das Emas");
            unitNames.add("Santa Maria");
            unitNames.add("São Sebastião");
            unitNames.add("Sobradinho");
            unitNames.add("Taguatinga");
        }

        cachedUnitNames.clear();
        cachedUnitNames.addAll(unitNames);

        if (selectedUnitName.isEmpty() && !cachedUnitNames.isEmpty()) {
            selectedUnitName = cachedUnitNames.get(0);
        }

        if (isAdded() && getActivity() != null) {
            requireActivity().runOnUiThread(this::configurarDropdownUnidadesUI);
        }
    }

    private void carregarAgendamentosInternal() {
        if (!isAdded() || getActivity() == null) return;

        SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        int idUsuario = preferences.getInt("id_usuario", -1);

        if (idUsuario == -1) return;

        List<DashboardAgendamento> tempAppointmentList = new ArrayList<>();

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT a.id_agendamento, p.nome_produto, u.nome_unidade, h.data_disponibilidade, h.hora_inicio, a.situacao " +
                         "FROM agendamento a " +
                         "JOIN disponibilidade h ON a.id_disponibilidade = h.id_disponibilidade " +
                         "JOIN produto_unidade pu ON h.id_produto_unidade = pu.id_produto_unidade " +
                         "JOIN produto p ON pu.id_produto = p.id_produto " +
                         "JOIN unidade u ON pu.id_unidade = u.id_unidade " +
                         "WHERE a.id_usuario = ? " +
                         "ORDER BY h.data_disponibilidade ASC, h.hora_inicio ASC";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, idUsuario);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    DashboardAgendamento agendamento = new DashboardAgendamento(
                            rs.getInt("id_agendamento"),
                            rs.getString("nome_produto"),
                            rs.getString("nome_unidade"),
                            rs.getString("data_disponibilidade"),
                            rs.getString("hora_inicio"),
                            rs.getString("situacao")
                    );
                    if (agendamento.isUpcoming()) tempAppointmentList.add(agendamento);
                }

                rs.close();
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                android.util.Log.e("DashboardFragment", "Erro ao carregar agendamentos", e);
            }
        }

        if (isAdded() && getActivity() != null) {
            requireActivity().runOnUiThread(() -> {
                if (binding != null) {
                    appointmentList.clear();
                    appointmentList.addAll(tempAppointmentList);
                    appointmentAdapter.notifyDataSetChanged();
                    binding.tvEmptyAppointments.setVisibility(appointmentList.isEmpty() ? View.VISIBLE : View.GONE);
                    atualizarLembrete(appointmentList.isEmpty() ? null : appointmentList.get(0));
                }
            });
        }
    }

    private void atualizarLembrete(DashboardAgendamento agendamento) {
        if (binding == null) return;

        appointmentList.removeIf(item -> !item.isUpcoming());
        if (appointmentAdapter != null) appointmentAdapter.notifyDataSetChanged();
        binding.tvEmptyAppointments.setVisibility(appointmentList.isEmpty() ? View.VISIBLE : View.GONE);

        long agora = System.currentTimeMillis();
        long limiteLembrete = TimeUnit.HOURS.toMillis(24);
        boolean existeAgendamentoProximo = false;
        for (DashboardAgendamento item : appointmentList) {
            long restante = item.dataHora.getTime() - agora;
            if (restante > 0 && restante <= limiteLembrete) {
                existeAgendamentoProximo = true;
                break;
            }
        }
        binding.notificationBadge.setVisibility(existeAgendamentoProximo ? View.VISIBLE : View.GONE);

        if (appointmentList.isEmpty()) {
            fecharPopupNotificacao();
            return;
        }

        if (popupNotificationBinding != null) {
            for (int i = 0; i < popupNotificationBinding.llNotificationAppointments.getChildCount(); i++) {
                View card = popupNotificationBinding.llNotificationAppointments.getChildAt(i);
                Object tag = card.getTag();
                if (tag instanceof DashboardAgendamento) {
                    preencherItemNotificacao(ItemNotificationAppointmentBinding.bind(card), (DashboardAgendamento) tag);
                }
            }
        }
    }

    private void preencherItemNotificacao(ItemNotificationAppointmentBinding itemBinding, DashboardAgendamento agendamento) {
        long restante = agendamento.dataHora.getTime() - System.currentTimeMillis();
        boolean emDestaque = restante > 0 && restante <= TimeUnit.HOURS.toMillis(24);

        itemBinding.tvNotificationService.setText(agendamento.servicoNome);
        itemBinding.tvNotificationDate.setText(agendamento.data + " \u00e0s " + agendamento.horario + " - " + agendamento.unidadeNome);
        itemBinding.tvNotificationCountdown.setText(calcularTextoContagem(Math.max(1, restante)));

        int fundo = Color.parseColor(emDestaque ? "#FFFFF0E3" : "#FFFFFFFF");
        int borda = Color.parseColor(emDestaque ? "#FFFF9800" : "#FFE0E0E0");
        int corTexto = Color.parseColor(emDestaque ? "#FFE87500" : "#FF667085");
        itemBinding.cardNotificationAppointment.setCardBackgroundColor(fundo);
        itemBinding.cardNotificationAppointment.setStrokeColor(borda);
        itemBinding.tvNotificationCountdown.setTextColor(corTexto);
    }
    private void abrirNotificacao() {
        if (binding == null) return;
        if (notificationPopup != null && notificationPopup.isShowing()) {
            notificationPopup.dismiss();
            return;
        }

        if (appointmentList.isEmpty()) {
            android.widget.Toast.makeText(requireContext(), "Nenhum agendamento futuro encontrado.", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }

        popupNotificationBinding = PopupNotificationBinding.inflate(getLayoutInflater());
        int totalAgendamentos = appointmentList.size();
        popupNotificationBinding.tvNotificationSummary.setText(totalAgendamentos +
                (totalAgendamentos == 1 ? " procedimento futuro" : " procedimentos futuros"));

        float density = getResources().getDisplayMetrics().density;
        int alturaCard = (int) (104 * density);
        int alturaMaxima = (int) (getResources().getDisplayMetrics().heightPixels * 0.55f);
        int alturaLista = Math.min(totalAgendamentos * alturaCard, alturaMaxima);
        popupNotificationBinding.svNotificationAppointments.getLayoutParams().height = alturaLista;

        for (DashboardAgendamento item : appointmentList) {
            ItemNotificationAppointmentBinding itemBinding = ItemNotificationAppointmentBinding.inflate(
                    getLayoutInflater(), popupNotificationBinding.llNotificationAppointments, false);
            itemBinding.getRoot().setTag(item);
            preencherItemNotificacao(itemBinding, item);
            itemBinding.getRoot().setOnClickListener(v -> {
                if (notificationPopup != null) notificationPopup.dismiss();
                Intent intent = new Intent(requireContext(), AgendamentoDetailActivity.class);
                intent.putExtra("id_agendamento", item.idAgendamento);
                startActivity(intent);
            });
            popupNotificationBinding.llNotificationAppointments.addView(itemBinding.getRoot());
        }
        int margem = (int) (16 * density);
        int largura = Math.min((int) (320 * density), getResources().getDisplayMetrics().widthPixels - margem * 2);
        notificationPopup = new PopupWindow(popupNotificationBinding.getRoot(), largura,
                ViewGroup.LayoutParams.WRAP_CONTENT, true);
        notificationPopup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        notificationPopup.setOutsideTouchable(true);
        notificationPopup.setElevation(12 * density);
        notificationPopup.setOnDismissListener(() -> {
            notificationPopup = null;
            popupNotificationBinding = null;
        });
        notificationPopup.showAsDropDown(binding.ibNotifications, 0, margem / 2, Gravity.END);
    }

    private String calcularTextoContagem(long restanteMillis) {
        long horas = TimeUnit.MILLISECONDS.toHours(restanteMillis);
        long minutos = TimeUnit.MILLISECONDS.toMinutes(restanteMillis) % 60;
        if (horas >= 24) {
            long dias = horas / 24;
            long horasRestantes = horas % 24;
            return "Seu procedimento \u00e9 em " + dias + (dias == 1 ? " dia" : " dias") +
                    (horasRestantes > 0 ? " e " + horasRestantes + (horasRestantes == 1 ? " hora." : " horas.") : ".");
        }
        if (horas > 0) {
            return "Faltam " + horas + (horas == 1 ? " hora e " : " horas e ") + minutos + " min para seu procedimento.";
        }
        return "Faltam " + Math.max(1, TimeUnit.MILLISECONDS.toMinutes(restanteMillis)) + " min para seu procedimento.";
    }

    private void fecharPopupNotificacao() {
        if (notificationPopup != null && notificationPopup.isShowing()) notificationPopup.dismiss();
    }

    private void carregarServicosInternal() {
        List<DashboardServico> tempServiceList = new ArrayList<>();

        java.util.Map<String, String> descricoes = new java.util.HashMap<>();
        descricoes.put("design de barba", "Design profissional de barba com acabamento impecável.");
        descricoes.put("corte masculino", "Corte de cabelo masculino moderno e personalizado.");
        descricoes.put("depilação", "Depilação corporal com técnicas seguras e eficientes.");
        descricoes.put("design de sobrancelhas", "Design e modelagem de sobrancelhas para valorizar o rosto.");
        descricoes.put("extensão de cílios", "Alongamento e extensão de cílios fio a fio.");
        descricoes.put("micropigmentação", "Micropigmentação estética para sobrancelhas ou lábios.");
        descricoes.put("maquiagem", "Maquiagem profissional para festas e eventos.");
        descricoes.put("drenagem linfática", "Massagem de drenagem linfática para redução de retenção de líquidos.");
        descricoes.put("massagem modeladora", "Massagem modeladora para redução de medidas e contorno corporal.");
        descricoes.put("manicure", "Cuidados completos para as unhas das mãos.");
        descricoes.put("pedicure", "Cuidados completos para as unhas dos pés.");
        descricoes.put("alongamento de unhas", "Alongamento em gel, acrílico ou fibra de vidro.");
        descricoes.put("spa dos pés", "Tratamento relaxante e esfoliação profunda para os pés.");
        descricoes.put("corte feminino", "Corte de cabelo feminino com estilo e acabamento profissional.");
        descricoes.put("escova", "Escova modeladora para todos os tipos de cabelo.");
        descricoes.put("chapinha", "Alinhamento capilar com chapinha.");
        descricoes.put("babyliss", "Modelagem de cachos com babyliss.");
        descricoes.put("coloração", "Coloração e retoque de raiz com produtos de alta qualidade.");
        descricoes.put("nutrição capilar", "Tratamento profundo de nutrição e reposição lipídica.");
        descricoes.put("reconstrução capilar", "Tratamento intensivo de reconstrução para cabelos danificados.");

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                String sql = "SELECT DISTINCT p.id_produto, p.nome_produto, p.descricao, p.imagem_anexo, pu.id_unidade " +
                             "FROM produto p " +
                             "JOIN produto_unidade pu ON p.id_produto = pu.id_produto " +
                             "JOIN unidade u ON pu.id_unidade = u.id_unidade " +
                             "WHERE LOWER(u.nome_unidade) = LOWER(?) AND u.situacao = 'A' ORDER BY p.nome_produto ASC";
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setString(1, selectedUnitName);
                ResultSet rs = ps.executeQuery();

                List<DashboardServico> produtosBrutos = new ArrayList<>();
                java.util.Set<Integer> produtosComVagas = new java.util.HashSet<>();
                int targetUnitId = -1;

                while (rs.next()) {
                    int idProd = rs.getInt("id_produto");
                    targetUnitId = rs.getInt("id_unidade");
                    String pNome = rs.getString("nome_produto");
                    String pDesc = rs.getString("descricao");
                    if (pDesc == null || pDesc.trim().isEmpty()) {
                        pDesc = descricoes.getOrDefault(pNome.toLowerCase(), "");
                    }
                    produtosBrutos.add(new DashboardServico(
                            idProd,
                            pNome,
                            pDesc,
                            rs.getString("imagem_anexo"),
                            false
                    ));
                }
                rs.close();
                ps.close();

                if (targetUnitId != -1) {
                    String sqlDisp = "SELECT pu.id_produto, d.total_vagas, IFNULL(a.ocupados, 0) as ocupados " +
                                     "FROM disponibilidade d " +
                                     "JOIN produto_unidade pu ON d.id_produto_unidade = pu.id_produto_unidade " +
                                     "LEFT JOIN (SELECT id_disponibilidade, COUNT(*) as ocupados FROM agendamento " +
                                     "WHERE situacao NOT IN ('Cancelado', 'Não Compareceu') GROUP BY id_disponibilidade) a " +
                                     "ON d.id_disponibilidade = a.id_disponibilidade " +
                                     "WHERE pu.id_unidade = ?";
                    PreparedStatement psDisp = conexao.prepareStatement(sqlDisp);
                    psDisp.setInt(1, targetUnitId);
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
                }

                for (DashboardServico ds : produtosBrutos) {
                    if (produtosComVagas.contains(ds.id)) {
                        ds.disponivel = true;
                    }
                    tempServiceList.add(ds);
                }

                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        if (isAdded() && getActivity() != null) {
            requireActivity().runOnUiThread(() -> {
                if (binding != null) {
                    serviceList.clear();
                    serviceList.addAll(tempServiceList);
                    serviceAdapter.notifyDataSetChanged();
                    binding.btnPrevServices.setEnabled(false);
                    binding.btnNextServices.setEnabled(false);
                    binding.btnPrevServices.setAlpha(0.3f);
                    binding.btnNextServices.setAlpha(0.3f);
                }
            });
        }
    }

    @Override
    public void onDestroyView() {
        reminderHandler.removeCallbacks(reminderTicker);
        fecharPopupNotificacao();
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
        Date dataHora;

        public DashboardAgendamento(int idAgendamento, String servicoNome, String unidadeNome, String data, String horario, String status) {
            this.idAgendamento = idAgendamento;
            this.servicoNome = servicoNome;
            this.unidadeNome = unidadeNome;
            this.dataHora = parseDataHora(data, horario);
            this.data = formatarData(data);
            this.horario = (horario != null && horario.length() >= 5) ? horario.substring(0, 5) : horario;
            this.status = status;
        }

        private Date parseDataHora(String dataIso, String hora) {
            if (dataIso == null || hora == null) return null;
            try {
                String horaCompleta = hora.length() >= 8 ? hora.substring(0, 8) : hora;
                return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        .parse(dataIso.substring(0, 10) + " " + horaCompleta);
            } catch (Exception ignored) {
                return null;
            }
        }

        boolean isUpcoming() {
            if (dataHora == null || !dataHora.after(new Date())) return false;
            String normalizedStatus = status == null ? "" : status.trim();
            return !normalizedStatus.equalsIgnoreCase("Cancelado")
                    && !normalizedStatus.equalsIgnoreCase("Realizado")
                    && !normalizedStatus.equalsIgnoreCase("N\u00e3o Compareceu")
                    && !normalizedStatus.equalsIgnoreCase("Nao Compareceu");
        }

        private String formatarData(String dataIso) {
            if (dataIso == null || dataIso.length() < 10) return dataIso;
            try {
                String[] partes = dataIso.split("-");
                if (partes.length == 3) {
                    return partes[2] + "/" + partes[1] + "/" + partes[0];
                }
            } catch (Exception e) {}
            return dataIso;
        }
    }

    static class DashboardServico {
        int id;
        String nome;
        String descricao;
        String imagemAnexo;
        boolean disponivel;

        public DashboardServico(int id, String nome, String descricao, String imagemAnexo, boolean disponivel) {
            this.id = id;
            this.nome = nome;
            this.descricao = descricao;
            this.imagemAnexo = imagemAnexo;
            this.disponivel = disponivel;
        }
    }

    class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.ViewHolder> {
        private final List<DashboardAgendamento> list;
        public AppointmentAdapter(List<DashboardAgendamento> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemAppointmentCardBinding itemBinding =
                ItemAppointmentCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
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
                Intent intent = new Intent(requireContext(), AgendamentoDetailActivity.class);
                intent.putExtra("id_agendamento", item.idAgendamento);
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            ItemAppointmentCardBinding binding;
            public ViewHolder(ItemAppointmentCardBinding binding) {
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
            ItemServiceBinding itemBinding =
                ItemServiceBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            DashboardServico item = list.get(position);
            holder.binding.tvServiceName.setText(item.nome);
            String infoText = selectedUnitName + (!item.descricao.isEmpty() ? " - " + item.descricao : "");
            holder.binding.tvServiceInfo.setText(infoText);

            boolean disponivel = item.disponivel;
            holder.binding.tvAvailabilityBadge.setText(disponivel ? "Disponível" : "Indisponível");
            int badgeColor = disponivel ? android.graphics.Color.parseColor("#4CAF50") : android.graphics.Color.parseColor("#F44336");
            holder.binding.tvAvailabilityBadge.setBackgroundTintList(android.content.res.ColorStateList.valueOf(badgeColor));

            String imageUrl = item.imagemAnexo;
            if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                com.bumptech.glide.Glide.with(holder.itemView.getContext())
                        .load(imageUrl)
                        .placeholder(R.drawable.ic_scissors)
                        .error(R.drawable.ic_scissors)
                        .centerCrop()
                        .into(holder.binding.ivServiceIcon);
            } else {
                holder.binding.ivServiceIcon.setImageResource(R.drawable.ic_scissors);
            }

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), AgendamentoActivity.class);
                intent.putExtra("selected_unit_name", selectedUnitName);
                intent.putExtra("selected_product_id", item.id);
                intent.putExtra("selected_product_name", item.nome);
                startActivity(intent);
            });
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
