package br.com.vinicius.desktop;

import java.awt.BorderLayout;
import java.io.IOException;
import java.net.ConnectException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

public class TelaPedidos extends JFrame {

    private static final Logger log = Logger.getLogger(TelaPedidos.class.getName());

    private final PedidoApi api = new PedidoApi();
    private final List<UUID> aguardando = new ArrayList<>();
    private boolean consultando = false;

    private final JTextField campoProduto = new JTextField(15);
    private final JTextField campoQuantidade = new JTextField(5);
    private final JButton botaoEnviar = new JButton("Enviar Pedido");
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[] {"Id", "Status"}, 0);

    public TelaPedidos() {
        super("Sistema de Pedidos");

        JPanel formulario = new JPanel();
        formulario.add(new JLabel("Produto:"));
        formulario.add(campoProduto);
        formulario.add(new JLabel("Quantidade:"));
        formulario.add(campoQuantidade);
        formulario.add(botaoEnviar);

        JTable tabela = new JTable(modelo);
        tabela.setDefaultEditor(Object.class, null); // nao editavel

        add(formulario, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        botaoEnviar.addActionListener(evento -> enviarPedido());
        new Timer(3000, evento -> consultarPendentes()).start();

        setSize(650, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void enviarPedido() {
        int quantidade;
        try {
            quantidade = Integer.parseInt(campoQuantidade.getText().trim());
        } catch (NumberFormatException e) {
            mostrarErro("Quantidade deve ser um número inteiro");
            return;
        }
        Pedido pedido = new Pedido(campoProduto.getText().trim(), quantidade);
        botaoEnviar.setEnabled(false);

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception { // thread separada
                api.enviar(pedido);
                return null;
            }

            @Override
            protected void done() { // de volta na EDT
                botaoEnviar.setEnabled(true);
                try {
                    get();
                    aguardando.add(pedido.getId());
                    modelo.addRow(new Object[] {pedido.getId(), "ENVIADO, AGUARDANDO PROCESSO"});
                    log.info("Pedido enviado: " + pedido.getId());
                } catch (ExecutionException e) {
                    log.log(Level.WARNING, "Erro ao enviar pedido", e.getCause());
                    mostrarErro(mensagemAmigavel(e.getCause()));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void consultarPendentes() {
        if (consultando || aguardando.isEmpty()) {
            return;
        }
        consultando = true;
        List<UUID> pendentes = new ArrayList<>(aguardando);

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                for (UUID id : pendentes) {
                    try {
                        String status = api.consultarStatus(id);
                        if (status.equals("SUCESSO") || status.equals("FALHA")) {
                            SwingUtilities.invokeLater(() -> atualizarLinha(id, status));
                        }
                    } catch (IOException e) {
                        log.log(Level.WARNING, "Erro ao consultar o pedido " + id, e);
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                consultando = false;
            }
        }.execute();
    }

    private void atualizarLinha(UUID id, String status) {
        aguardando.remove(id);
        for (int linha = 0; linha < modelo.getRowCount(); linha++) {
            if (modelo.getValueAt(linha, 0).equals(id)) {
                modelo.setValueAt(status, linha, 1);
            }
        }
    }

    private String mensagemAmigavel(Throwable erro) {
        if (erro instanceof ConnectException) {
            return "Servidor offline. Verifique se o backend está rodando.";
        }
        return "Não foi possível enviar o pedido: " + erro.getMessage();
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaPedidos().setVisible(true));
    }
}