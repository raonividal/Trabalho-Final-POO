package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import model.Bomboniere;
import model.Sessao;

public class ComponentesCinema {

    //Define as cores que serao utilizadas no progama do cinema
    public static final Color COR_FUNDO        = new Color(18, 18, 24);
    public static final Color COR_SURFACE      = new Color(28, 28, 36);
    public static final Color COR_CARD         = new Color(34, 34, 44);
    public static final Color COR_CARD_HOVER   = new Color(42, 42, 54);
    public static final Color COR_BORDA        = new Color(58, 58, 74);
    public static final Color COR_DESTAQUE     = new Color(229, 9, 20);
    public static final Color COR_DESTAQUE_HOV = new Color(248, 35, 46);
    public static final Color COR_SUCESSO      = new Color(46, 204, 113);
    public static final Color COR_SELECIONADO  = new Color(243, 156, 18);
    public static final Color COR_VIP_OURO     = new Color(241, 196, 15);
    public static final Color COR_IMAX_ROXO    = new Color(155, 89, 182);
    public static final Color COR_INFO_AZUL    = new Color(52, 152, 219);
    public static final Color COR_OCUPADO      = new Color(68, 68, 80);
    public static final Color COR_TEXTO        = new Color(245, 245, 250);
    public static final Color COR_TEXTO_SEC    = new Color(165, 168, 185);
    
    
    //Card arrendondado com a sombra e destaque quando passar o mouse
    public static class CardArrendondadoPanel extends JPanel {

        //Guarda as informações para os cantos arrendondados e se o mouse esta em cima
        private final int raio;
        private final Color corFundo;
        private final Color corBorda;
        private boolean hovered = false;

        public CardArrendondadoPanel (int raio, Color corFundo, Color corBorda, boolean interativo) {

            this.raio = raio;
            this.corFundo = corFundo;
            this.corBorda = corBorda;
            setOpaque(false);

            //Observa se o mouse passa por cima para redesenhar o card
            if (interativo) {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
                });
            }
        }

        @Override
        protected void paintComponent(Graphics g) {

            //Serve para suavizar as bordas e nao ficar pixelado
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            //Cria um retangulo deslocado para criar o efeito de sombra
            g2.setColor(new Color(0, 0, 0, 55));
            g2.fill(new RoundRectangle2D.Float(2, 3, w - 4, h - 3, raio, raio));

            //Pinta o corpo principal do card
            g2.setColor(hovered ? COR_CARD_HOVER : corFundo);
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 2, h - 2, raio, raio));

            //Contorna o card com uma borda se o mouse estiver em cima
            g2.setColor(hovered ? COR_DESTAQUE : corBorda);
            g2.setStroke(new BasicStroke(hovered ? 1.5f : 1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 3, h - 3, raio, raio));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    //Cria os botoes pesonalizados com cantos arrendondados
    public static class BotaoArredondado extends JButton {
        private final Color corNormal;
        private final Color corHover;
        private final int raio;
        private boolean hovered = false;

        public BotaoArredondado(String texto, Color corNormal, Color corHover, Color corTexto, int raio) {
            super(texto);
            this.corNormal = corNormal;
            this.corHover = corHover;
            this.raio = raio;
            setForeground(corTexto);
            setFont(new Font("SansSerif", Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(10, 16, 10, 16));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? corHover : corNormal);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), raio, raio));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    //Etiqueta colorida para destaque
    public static class BadgePill extends JLabel {
        private final Color corBase;

        public BadgePill(String texto, Color corBase) {
            super(texto);
            this.corBase = corBase;
            setFont(new Font("SansSerif", Font.BOLD, 10));
            setForeground(Color.WHITE);
            setBorder(new EmptyBorder(3, 8, 3, 8));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(corBase);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    //Poster colorido para indicar a sessao e o filme de acordo com o genero
    public static class PosterFilmePanel extends JPanel {
        private final Sessao sessao;

        public PosterFilmePanel(Sessao sessao) {
            this.sessao = sessao;
            setOpaque(false);
        }

        private Color escolherCorPorGenero(String genero) {
            if (genero == null) return new Color(27, 79, 114);
            String g = genero.toLowerCase();
            if (g.contains("ficção")) return new Color(180, 95, 6);
            if (g.contains("ação")) return new Color(153, 0, 0);
            if (g.contains("animação")) return new Color(46, 134, 193);
            if (g.contains("drama")) return new Color(30, 132, 73);
            if (g.contains("terror") || g.contains("suspense")) return new Color(74, 35, 90);
            if (g.contains("comédia")) return new Color(160, 64, 0);
            return new Color(27, 79, 114);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            String genero = sessao.getFilme().getGenero();
            Color c1 = escolherCorPorGenero(genero);
            g2.setPaint(new GradientPaint(0, 0, c1, w, h, c1.darker().darker()));
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));

            g2.setColor(new Color(255, 255, 255, 28));
            g2.fillOval(-20, -30, w / 2, h);

            g2.setColor(new Color(0, 0, 0, 75));
            for (int y = 10; y < h - 10; y += 18) {
                g2.fillRoundRect(6, y, 6, 10, 3, 3);
                g2.fillRoundRect(w - 12, y, 6, 10, 3, 3);
            }

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 26));
            FontMetrics fmIcon = g2.getFontMetrics();
            String icone = sessao.is3D() ? "🕶️" : "🎞️";
            g2.drawString(icone, (w - fmIcon.stringWidth(icone)) / 2, h / 2 - 2);

            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            FontMetrics fmGen = g2.getFontMetrics();
            String gen = genero.toUpperCase();
            g2.drawString(gen, (w - fmGen.stringWidth(gen)) / 2, h / 2 + 24);
            g2.dispose();
        }
    }

    //Banner customizado para os produtos da bomboniere
    public static class ProdutoBomboniereBanner extends JPanel {
        private final Bomboniere prod;

        public ProdutoBomboniereBanner(Bomboniere prod) {
            this.prod = prod;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            boolean isCombo = "COMBOS".equalsIgnoreCase(prod.getCategoria());
            Color c1 = isCombo ? new Color(180, 45, 25) : new Color(48, 52, 74);
            Color c2 = isCombo ? new Color(95, 20, 28)  : new Color(28, 30, 44);
            g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));

            g2.setFont(new Font("SansSerif", Font.PLAIN, 36));
            String icone = prod.getIcone() != null ? prod.getIcone() : "🍿";
            g2.drawString(icone, 18, h / 2 + 13);

            g2.setColor(new Color(0, 0, 0, 90));
            g2.fillRoundRect(w - 102, 12, 88, 22, 10, 10);
            g2.setColor(isCombo ? COR_VIP_OURO : COR_TEXTO);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            String cat = (prod.getCategoria() != null ? prod.getCategoria() : "ITEM").toUpperCase();
            g2.drawString(cat, w - 102 + (88 - fm.stringWidth(cat)) / 2, 27);
            g2.dispose();
        }
    }

    //Cria a tela curva que indica onde a tela do cinema se localiza com o feixe de luz
    public static class TelaCinemaPanel extends JPanel {
        public TelaCinemaPanel() { setOpaque(false); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();

            GradientPaint feixe = new GradientPaint(w / 2f, 16, new Color(220, 225, 255, 42), w / 2f, 54, new Color(220, 225, 255, 0));
            g2.setPaint(feixe);
            g2.fillPolygon(new int[]{45, w - 45, w - 10, 10}, new int[]{24, 24, 54, 54}, 4);

            g2.setColor(new Color(215, 220, 235));
            g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new QuadCurve2D.Float(35, 26, w / 2f, 4, w - 35, 26));

            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(COR_TEXTO_SEC);
            FontMetrics fm = g2.getFontMetrics();
            String txt = "T  E  L  A";
            g2.drawString(txt, (w - fm.stringWidth(txt)) / 2, 42);
            g2.dispose();
        }
    }

    //Desesnha um botao no formato de uma poltrona e muda a cor se estiver ocupado
    public static class BotaoPoltrona extends JButton {
        private final boolean ocupado;
        private boolean selecionado;

        public BotaoPoltrona(String codigo, boolean ocupado) {
            super(codigo);
            this.ocupado = ocupado;
            setPreferredSize(new Dimension(42, 34));
            setFont(new Font("SansSerif", Font.BOLD, 10));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            if (!ocupado) setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        public void setSelecionado(boolean selecionado) {
            this.selecionado = selecionado;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color corPoltrona = ocupado ? COR_OCUPADO : (selecionado ? COR_SELECIONADO : COR_SUCESSO);
            int w = getWidth(), h = getHeight();

            g2.setColor(corPoltrona);
            g2.fillRoundRect(6, 2, w - 12, h - 10, 7, 7);
            g2.fillRoundRect(2, 9, w - 4, h - 11, 9, 9);

            g2.setColor(new Color(0, 0, 0, 50));
            g2.drawLine(6, 10, w - 6, 10);

            g2.setColor(ocupado ? new Color(155, 155, 168) : Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2, ((h - fm.getHeight()) / 2) + fm.getAscent() + 2);
            g2.dispose();
        }
    }

    //Botao de filtro de categoria 
    public static JToggleButton criarPillFiltro(String texto, boolean selecionado) {
        JToggleButton btn = new JToggleButton(texto, selecionado);
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBackground(selecionado ? COR_DESTAQUE : COR_CARD);
        btn.setForeground(Color.WHITE);
        btn.setBorder(new CompoundBorder(new LineBorder(COR_BORDA, 1, true), new EmptyBorder(5, 12, 5, 12)));
        btn.addChangeListener(e -> btn.setBackground(btn.isSelected() ? COR_DESTAQUE : COR_CARD));
        return btn;
    }

    //Cria uma caixa de texto 
    public static JTextField criarCampoTexto(String valorInicial) {
        JTextField txt = new JTextField(valorInicial);
        estilizarCampo(txt);
        return txt;
    }

    //Aplica o tema das cores do cinema a qualquer caixa de texto
    public static void estilizarCampo(JTextField campo) {
        campo.setMaximumSize(new Dimension(320, 38));
        campo.setBackground(new Color(46, 46, 60));
        campo.setForeground(COR_TEXTO);
        campo.setCaretColor(Color.WHITE);
        campo.setBorder(new CompoundBorder(
            new LineBorder(COR_BORDA, 1, true),
            new EmptyBorder(6, 12, 6, 12)
        ));
    }

    //Define a cor da etiqueta que identifica o tipo da sala 
    public static Color corBadgeSala(String tipoSala) {
        if (tipoSala == null) return COR_INFO_AZUL;
        if (tipoSala.equalsIgnoreCase("IMAX")) return COR_IMAX_ROXO;
        if (tipoSala.equalsIgnoreCase("VIP")) return new Color(212, 172, 13);
        return COR_INFO_AZUL;
    }

    //Mapeia a cor de acordo com as classificacoes
    public static Color corClassificacao(int idade) {
        if (idade == 0) return new Color(39, 174, 96);
        if (idade <= 10) return new Color(41, 128, 185);
        if (idade <= 12) return new Color(241, 196, 15);
        if (idade <= 14) return new Color(230, 126, 34);
        if (idade <= 16) return new Color(192, 57, 43);
        return new Color(25, 25, 30);
    }
}