import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class TodoApp {

    private static final Path ARQUIVO = Path.of("tarefas.txt");
    // Cores do tema em uso (definidas por aplicarTema)
    private static Color FUNDO, DESTAQUE, TEXTO, CINZA, CARTAO, BORDA, SELECAO, TRILHO;
    private static int tema = 0;
    private static final String[] TEMAS = {"Colorido", "Branco", "Preto"};

    static { aplicarTema(); }

    private static void aplicarTema() {
        int[][] cores = {
            // fundo, destaque, texto, cinza, cartão, borda, seleção, trilho
            {0xF5F6FA, 0x6352E6, 0x232634, 0x8C90A0, 0xFFFFFF, 0xE4E6F0, 0xE4E1FC, 0xE1E2EC},
            {0xFFFFFF, 0x000000, 0x000000, 0x6B6B6B, 0xFFFFFF, 0xCCCCCC, 0xE6E6E6, 0xDDDDDD},
            {0x000000, 0xFFFFFF, 0xFFFFFF, 0x9A9A9A, 0x141414, 0x383838, 0x2E2E2E, 0x2A2A2A}
        };
        int[] c = cores[tema];
        FUNDO = new Color(c[0]);
        DESTAQUE = new Color(c[1]);
        TEXTO = new Color(c[2]);
        CINZA = new Color(c[3]);
        CARTAO = new Color(c[4]);
        BORDA = new Color(c[5]);
        SELECAO = new Color(c[6]);
        TRILHO = new Color(c[7]);
    }

    private static class Item {
        String titulo;
        boolean feita;
        Item(String titulo, boolean feita) { this.titulo = titulo; this.feita = feita; }
    }

    private final List<Item> tarefas = new ArrayList<>();
    private final DefaultListModel<Item> visiveis = new DefaultListModel<>();
    private final JList<Item> lista = new JList<>(visiveis);
    private final JLabel resumo = new JLabel();
    private final JProgressBar progresso = new JProgressBar(0, 100);
    private int filtro = 0; // 0 todas, 1 pendentes, 2 concluídas
    private JFrame janela;

    private final JTextField campo = new JTextField() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = suave(g);
                g2.setColor(CINZA);
                g2.setFont(getFont());
                g2.drawString("O que você precisa fazer?", getInsets().left,
                        (getHeight() + g2.getFontMetrics().getAscent()) / 2 - 2);
                g2.dispose();
            }
        }
    };

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TodoApp().abrir());
    }

    private static Graphics2D suave(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    private static Font fonte(int estilo, int tamanho) {
        return new Font(Font.SANS_SERIF, estilo, tamanho);
    }

    private void abrir() {
        carregar();
        janela = new JFrame("Minhas Tarefas");
        Image icone = criarIcone();
        janela.setIconImage(icone);
        if (Taskbar.isTaskbarSupported()
                && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
            Taskbar.getTaskbar().setIconImage(icone);
        }

        JLabel titulo = new JLabel("Minhas Tarefas");
        titulo.setFont(fonte(Font.BOLD, 28));
        titulo.setForeground(TEXTO);
        resumo.setFont(fonte(Font.PLAIN, 14));
        resumo.setForeground(CINZA);
        progresso.setForeground(DESTAQUE);
        progresso.setBackground(TRILHO);
        progresso.setBorderPainted(false);
        progresso.setPreferredSize(new Dimension(0, 8));

        campo.setFont(fonte(Font.PLAIN, 15));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        campo.setBackground(CARTAO);
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.addActionListener(e -> adicionar());

        JButton adicionar = new JButton("+ Adicionar");
        estilizar(adicionar, DESTAQUE, CARTAO);
        adicionar.addActionListener(e -> adicionar());

        JPanel entrada = transparente(new BorderLayout(8, 0));
        entrada.add(campo);
        entrada.add(adicionar, BorderLayout.EAST);

        JPanel filtros = transparente(new FlowLayout(FlowLayout.LEFT, 0, 0));
        ButtonGroup grupo = new ButtonGroup();
        String[] nomes = {"Todas", "Pendentes", "Concluídas"};
        for (int i = 0; i < nomes.length; i++) {
            final int opcao = i;
            JToggleButton b = new JToggleButton(nomes[i], i == 0);
            estilizar(b, FUNDO, CINZA);
            b.addItemListener(e -> {
                b.setBackground(b.isSelected() ? SELECAO : FUNDO);
                b.setForeground(b.isSelected() ? DESTAQUE : CINZA);
            });
            if (i == 0) {
                b.setBackground(SELECAO);
                b.setForeground(DESTAQUE);
            }
            b.addActionListener(e -> { filtro = opcao; atualizar(); });
            grupo.add(b);
            filtros.add(b);
        }

        JPanel topo = transparente(new GridLayout(0, 1, 0, 8));
        JButton botaoTema = new JButton("Tema: " + TEMAS[tema]);
        estilizar(botaoTema, SELECAO, TEXTO);
        botaoTema.addActionListener(e -> trocarTema());
        JPanel cabecalho = transparente(new BorderLayout());
        cabecalho.add(titulo);
        cabecalho.add(botaoTema, BorderLayout.EAST);
        topo.add(cabecalho);
        topo.add(resumo);
        topo.add(progresso);
        topo.add(entrada);
        topo.add(filtros);

        configurarLista();
        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setBorder(null);
        rolagem.getViewport().setBackground(FUNDO);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);

        JLabel dica = new JLabel("Clique no círculo para concluir · duplo clique para editar · × para excluir");
        dica.setFont(fonte(Font.PLAIN, 12));
        dica.setForeground(CINZA);

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(FUNDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(24, 28, 16, 28));
        raiz.add(topo, BorderLayout.NORTH);
        raiz.add(rolagem);
        raiz.add(dica, BorderLayout.SOUTH);

        atualizar();
        janela.setContentPane(raiz);
        janela.setSize(560, 680);
        janela.setMinimumSize(new Dimension(520, 520));
        janela.setLocationRelativeTo(null);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setVisible(true);
        campo.requestFocusInWindow();
    }

    /** Desenha um ícone de lista, parecido com o emoji de prancheta. */
    private static Image criarIcone() {
        BufferedImage imagem = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = suave(imagem.getGraphics());
        g.setColor(new Color(0xB9773F)); // prancheta
        g.fillRoundRect(6, 4, 52, 58, 10, 10);
        g.setColor(Color.WHITE); // papel
        g.fillRect(12, 12, 40, 44);
        g.setColor(new Color(0x9AA0AA)); // prendedor
        g.fillRoundRect(21, 1, 22, 14, 6, 6);
        g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int y = 23; y <= 45; y += 11) {
            g.setColor(new Color(0x2EAD5B));
            g.drawPolyline(new int[] {17, 20, 25}, new int[] {y, y + 3, y - 3}, 3);
            g.setColor(new Color(0x444A57));
            g.drawLine(32, y, 46, y);
        }
        g.dispose();
        return imagem;
    }

    /** Passa para o próximo tema e recria a janela. */
    private void trocarTema() {
        tema = (tema + 1) % TEMAS.length;
        aplicarTema();
        TodoApp nova = new TodoApp();
        nova.abrir();
        nova.campo.setText(campo.getText());
        nova.janela.setBounds(janela.getBounds());
        janela.dispose();
    }

    private static JPanel transparente(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    private static void estilizar(AbstractButton b, Color fundo, Color texto) {
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setBackground(fundo);
        b.setForeground(texto);
        b.setFont(fonte(Font.BOLD, 13));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void configurarLista() {
        lista.setBackground(FUNDO);
        lista.setFixedCellHeight(62);
        lista.setFixedCellWidth(10); // a largura acompanha a janela
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setCellRenderer((l, item, i, selecionado, foco) -> new Cartao(item, selecionado));
        lista.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int i = lista.locationToIndex(e.getPoint());
                if (i < 0 || !lista.getCellBounds(i, i).contains(e.getPoint())) return;
                Item item = visiveis.get(i);
                if (e.getX() < 52) alternar(item);
                else if (e.getX() > lista.getWidth() - 48) excluir(item);
                else if (e.getClickCount() == 2) editar(item);
            }
        });
        atalho("SPACE", this::alternar);
        atalho("ENTER", this::editar);
        atalho("DELETE", this::excluir);
    }

    private void atalho(String tecla, java.util.function.Consumer<Item> acao) {
        lista.getInputMap().put(KeyStroke.getKeyStroke(tecla), tecla);
        lista.getActionMap().put(tecla, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Item item = lista.getSelectedValue();
                if (item != null) acao.accept(item);
            }
        });
    }

    /** Desenho de cada tarefa. */
    private static class Cartao extends JComponent {
        private final Item item;
        private final boolean selecionado;

        Cartao(Item item, boolean selecionado) {
            this.item = item;
            this.selecionado = selecionado;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suave(g);
            int w = getWidth();
            g2.setColor(CARTAO);
            g2.fillRoundRect(1, 4, w - 3, 54, 16, 16);
            g2.setColor(selecionado ? DESTAQUE : BORDA);
            g2.drawRoundRect(1, 4, w - 3, 54, 16, 16);

            g2.setStroke(new BasicStroke(2f));
            g2.setColor(DESTAQUE);
            if (item.feita) {
                g2.fillOval(18, 20, 22, 22);
                g2.setColor(CARTAO);
                g2.drawPolyline(new int[] {23, 27, 35}, new int[] {31, 35, 26}, 3);
            } else {
                g2.drawOval(18, 20, 22, 22);
            }

            g2.setFont(fonte(Font.PLAIN, 15));
            FontMetrics fm = g2.getFontMetrics();
            String texto = item.titulo;
            if (fm.stringWidth(texto) > w - 110) {
                while (!texto.isEmpty() && fm.stringWidth(texto + "…") > w - 110) {
                    texto = texto.substring(0, texto.length() - 1);
                }
                texto += "…";
            }
            g2.setColor(item.feita ? CINZA : TEXTO);
            g2.drawString(texto, 54, 36);
            if (item.feita) g2.drawLine(54, 31, 54 + fm.stringWidth(texto), 31);

            g2.setColor(CINZA);
            g2.drawLine(w - 30, 26, w - 20, 36);
            g2.drawLine(w - 20, 26, w - 30, 36);
            g2.dispose();
        }
    }

    private void adicionar() {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) return;
        tarefas.add(0, new Item(texto, false));
        campo.setText("");
        salvarEAtualizar();
    }

    private void alternar(Item item) {
        item.feita = !item.feita;
        salvarEAtualizar();
    }

    private void editar(Item item) {
        String novo = (String) JOptionPane.showInputDialog(janela, "Editar tarefa:", "Editar",
                JOptionPane.PLAIN_MESSAGE, null, null, item.titulo);
        if (novo == null || novo.isBlank()) return;
        item.titulo = novo.trim();
        salvarEAtualizar();
    }

    private void excluir(Item item) {
        int resposta = JOptionPane.showConfirmDialog(janela, "Excluir esta tarefa?", "Excluir",
                JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) return;
        tarefas.remove(item);
        salvarEAtualizar();
    }

    private void atualizar() {
        visiveis.clear();
        int feitas = 0;
        for (Item t : tarefas) {
            if (t.feita) feitas++;
            if (filtro == 0 || t.feita == (filtro == 2)) visiveis.addElement(t);
        }
        resumo.setText(tarefas.isEmpty() ? "Nenhuma tarefa ainda. Adicione a primeira!"
                : feitas + " de " + tarefas.size() + " concluídas");
        progresso.setValue(tarefas.isEmpty() ? 0 : feitas * 100 / tarefas.size());
    }

    private void salvarEAtualizar() {
        try {
            Files.write(ARQUIVO, tarefas.stream()
                    .map(t -> (t.feita ? "1|" : "0|") + t.titulo).toList());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(janela, "Não foi possível salvar: " + e.getMessage());
        }
        atualizar();
    }

    private void carregar() {
        if (!Files.exists(ARQUIVO)) return;
        try {
            for (String linha : Files.readAllLines(ARQUIVO)) {
                if (linha.length() < 2) continue;
                tarefas.add(new Item(linha.substring(2), linha.startsWith("1|")));
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível ler as tarefas: " + e.getMessage());
            System.exit(1); // evita sobrescrever o arquivo
        }
    }
}