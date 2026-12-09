package com.senacdf.belezamobile.ui.Dashboard;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.Manifest;
import android.app.AlertDialog;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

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
import com.senacdf.belezamobile.notifications.AppointmentReminder;
import com.senacdf.belezamobile.notifications.AppointmentReminderScheduler;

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

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Solicitar permissão de localização
        if (androidx.core.content.ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.ACCESS_FINE_LOCATION) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            androidx.core.app.ActivityCompat.requestPermissions(requireActivity(), new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION}, 100);
        }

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
        solicitarPermissaoNotificacoes();
        carregarDadosDashboard(false);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                carregarDadosDashboard(true);
            }
        }
    }

    private void solicitarPermissaoNotificacoes() {
        if (Build.VERSION.SDK_INT < 33 || requireContext().checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == android.content.pm.PackageManager.PERMISSION_GRANTED) return;

        SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        if (preferences.getBoolean("notification_permission_prompted", false)) return;

        new AlertDialog.Builder(requireContext())
                .setTitle("Ativar lembretes")
                .setMessage("Permita as notificações para receber um aviso 24 horas antes dos seus agendamentos.")
                .setNegativeButton("Agora não", (dialog, which) ->
                        preferences.edit().putBoolean("notification_permission_prompted", true).apply())
                .setPositiveButton("Ativar", (dialog, which) -> {
                    preferences.edit().putBoolean("notification_permission_prompted", true).apply();
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 241);
                })
                .show();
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
            Context appContext = requireContext().getApplicationContext();
            Executors.newSingleThreadExecutor().execute(() -> sincronizarLembretesAgendamentos(appContext));
            return;
        }

        mostrarCarregamento(true);
        Context appContext = requireContext().getApplicationContext();
        Executors.newSingleThreadExecutor().execute(() -> {
            carregarUnidadesDashboardInternal();
            carregarAgendamentosInternal();
            sincronizarLembretesAgendamentos(appContext);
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
        java.util.Map<String, double[]> coords = new java.util.HashMap<>();
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                PreparedStatement ps = conexao.prepareStatement("SELECT nome_unidade, latitude, longitude FROM unidade WHERE situacao = 'A'");
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    String nome = rs.getString("nome_unidade");
                    double lat = rs.getDouble("latitude");
                    double lon = rs.getDouble("longitude");
                    unitNames.add(nome);
                    if (!rs.wasNull()) {
                        coords.put(nome, new double[]{lat, lon});
                    }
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
            unitNames.add("Candangolândia");
        }

        // Obter localização do usuário e ordenar por proximidade (pegando coordenadas 100% do banco; unidades nulas vão para o final)
        android.location.LocationManager locationManager = (android.location.LocationManager) requireContext().getSystemService(Context.LOCATION_SERVICE);
        android.location.Location userLocation = null;
        if (locationManager != null && androidx.core.content.ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            try {
                userLocation = locationManager.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER);
                if (userLocation == null) {
                    userLocation = locationManager.getLastKnownLocation(android.location.LocationManager.NETWORK_PROVIDER);
                }
            } catch (SecurityException ignored) {}
        }

        if (userLocation != null && !"default".equals(userLocation.getProvider())) {
            final double userLat = userLocation.getLatitude();
            final double userLon = userLocation.getLongitude();
            SharedPreferences prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
            int idUsuarioReal = prefs.getInt("id_usuario", -1);
            if (idUsuarioReal != -1) {
                Executors.newSingleThreadExecutor().execute(() -> {
                    Connection conn = ConexaoMySQL.conectar();
                    if (conn != null) {
                        try {
                            PreparedStatement psUp = conn.prepareStatement("UPDATE modelo SET latitude = ?, longitude = ? WHERE id_usuario = ?");
                            psUp.setDouble(1, userLat);
                            psUp.setDouble(2, userLon);
                            psUp.setInt(3, idUsuarioReal);
                            psUp.executeUpdate();
                            psUp.close();
                            ConexaoMySQL.fecharConexao(conn);
                        } catch (SQLException e) {
                            e.printStackTrace();
                        }
                    }
                });
            }
        }

        if (userLocation == null) {
            userLocation = new android.location.Location("default");
            userLocation.setLatitude(-15.7942);
            userLocation.setLongitude(-47.8822);
        }

        final android.location.Location locUser = userLocation;
        java.util.Collections.sort(unitNames, (u1, u2) -> {
            double[] c1 = coords.get(u1);
            double[] c2 = coords.get(u2);

            float dist1 = Float.MAX_VALUE;
            float dist2 = Float.MAX_VALUE;

            if (c1 != null && c1[0] != 0.0) {
                float[] results = new float[1];
                android.location.Location.distanceBetween(locUser.getLatitude(), locUser.getLongitude(), c1[0], c1[1], results);
                dist1 = results[0];
            }
            if (c2 != null && c2[0] != 0.0) {
                float[] results = new float[1];
                android.location.Location.distanceBetween(locUser.getLatitude(), locUser.getLongitude(), c2[0], c2[1], results);
                dist2 = results[0];
            }

            return Float.compare(dist1, dist2);
        });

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
                    "JOIN modelo m ON a.id_modelo = m.id_modelo " +
                    "WHERE m.id_usuario = ? AND a.situacao IN ('CONFIRMADO', 'Pendente', 'Confirmado') " +
                    "ORDER BY h.data_disponibilidade DESC, h.hora_inicio DESC LIMIT 1";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, idUsuario);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    tempAppointmentList.add(new DashboardAgendamento(
                            rs.getInt("id_agendamento"),
                            rs.getString("nome_produto"),
                            rs.getString("nome_unidade"),
                            rs.getString("data_disponibilidade"),
                            rs.getString("hora_inicio"),
                            rs.getString("situacao")
                    ));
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
                }
            });
        }
    }

    private void sincronizarLembretesAgendamentos(Context appContext) {
        SharedPreferences preferences = appContext.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        int idUsuario = preferences.getInt("id_usuario", -1);
        List<AppointmentReminder> lembretes = new ArrayList<>();
        if (idUsuario == -1) {
            AppointmentReminderScheduler.sync(appContext, lembretes);
            return;
        }

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT a.id_agendamento, p.nome_produto, u.nome_unidade, h.data_disponibilidade, h.hora_inicio, a.situacao " +
                    "FROM agendamento a " +
                    "JOIN disponibilidade h ON a.id_disponibilidade = h.id_disponibilidade " +
                    "JOIN produto_unidade pu ON h.id_produto_unidade = pu.id_produto_unidade " +
                    "JOIN produto p ON pu.id_produto = p.id_produto " +
                    "JOIN unidade u ON pu.id_unidade = u.id_unidade " +
                    "WHERE a.id_usuario = ? ORDER BY h.data_disponibilidade ASC, h.hora_inicio ASC";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, idUsuario);
                ResultSet rs = ps.executeQuery();
                SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                parser.setLenient(false);
                while (rs.next()) {
                    String status = rs.getString("situacao");
                    if (statusFinalizado(status)) continue;
                    String data = rs.getString("data_disponibilidade");
                    String hora = rs.getString("hora_inicio");
                    if (data == null || hora == null) continue;
                    String horaCompleta = hora.length() >= 8 ? hora.substring(0, 8) : hora + ":00";
                    Date dataHora;
                    try {
                        dataHora = parser.parse(data.substring(0, 10) + " " + horaCompleta);
                    } catch (Exception ignored) {
                        continue;
                    }
                    if (dataHora != null && dataHora.getTime() > System.currentTimeMillis()) {
                        lembretes.add(new AppointmentReminder(rs.getInt("id_agendamento"),
                                rs.getString("nome_produto"), rs.getString("nome_unidade"), dataHora.getTime()));
                    }
                }
                rs.close();
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                android.util.Log.e("DashboardFragment", "Erro ao sincronizar lembretes", e);
                return;
            }
        } else {
            return;
        }

        AppointmentReminderScheduler.sync(appContext, lembretes);
    }

    private boolean statusFinalizado(String status) {
        if (status == null) return false;
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        return normalized.equals("CANCELADO") || normalized.equals("REALIZADO")
                || normalized.equals("N\u00c3O COMPARECEU") || normalized.equals("NAO COMPARECEU");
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
            this.data = formatarData(data);
            this.horario = (horario != null && horario.length() >= 5) ? horario.substring(0, 5) : horario;
            this.status = status;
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