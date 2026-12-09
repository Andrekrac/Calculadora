
import java.awt.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import javax.swing.*;

public class Calculadora {

    private static final Color VERMELHO = new Color(180, 18, 27);
    private static final Color PRETO = Color.BLACK;
    private static final Color BRANCO = Color.WHITE;

    private static JTextField visor;

    private static double primeiroNumero = 0;
    private static String operador = "";
    private static boolean novoNumero = true;

    private static final DecimalFormat formato
            = new DecimalFormat(
                    "0.##########",
                    DecimalFormatSymbols.getInstance(
                            new Locale("pt", "BR")
                    )
            );

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Calculadora::criarJanela);
    }

    private static void criarJanela() {

        JFrame janela = new JFrame("Calculadora Java");

        janela.setSize(350, 480);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLocationRelativeTo(null);
        janela.setResizable(false);
        janela.getContentPane().setBackground(PRETO);
        janela.setLayout(new BorderLayout(10, 10));

        visor = new JTextField("0");

        visor.setFont(new Font("Arial", Font.BOLD, 32));
        visor.setHorizontalAlignment(JTextField.RIGHT);
        visor.setEditable(false);
        visor.setBackground(PRETO);
        visor.setForeground(BRANCO);
        visor.setBorder(
                BorderFactory.createEmptyBorder(20, 15, 20, 15)
        );

        JPanel painel = new JPanel(new GridLayout(5, 4, 8, 8));

        painel.setBackground(PRETO);
        painel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        String[] botoes = {
            "C", "⌫", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "0", ".", "=", " "
        };

        for (String texto : botoes) {

            JButton botao = new JButton(texto);

            botao.setFont(new Font("Arial", Font.BOLD, 20));
            botao.setForeground(BRANCO);

            boolean operadorBotao
                    = "+-×÷=".contains(texto) && !texto.isEmpty();

            botao.setBackground(
                    operadorBotao
                            ? VERMELHO
                            : new Color(40, 40, 40)
            );

            botao.setFocusPainted(false);

            if (texto.equals(" ")) {
                botao.setEnabled(false);
            } else {
                botao.addActionListener(e -> processarClique(texto));
            }

            painel.add(botao);
        }

        janela.add(visor, BorderLayout.NORTH);
        janela.add(painel, BorderLayout.CENTER);

        janela.setVisible(true);
    }

    private static void processarClique(String texto) {

        if (texto.matches("[0-9]")) {
            adicionarNumero(texto);
            return;
        }

        switch (texto) {

            case ".":
                adicionarVirgula();
                break;

            case "+":
            case "-":
            case "×":
            case "÷":
                selecionarOperador(texto);
                break;

            case "=":
                calcularResultado();
                break;

            case "C":
                limpar();
                break;

            case "⌫":
                apagarNumero();
                break;

            case "%":
                calcularPorcentagem();
                break;
        }
    }

    private static void adicionarNumero(String numero) {

        if (novoNumero || visor.getText().equals("0")) {
            visor.setText(numero);
            novoNumero = false;
        } else if (visor.getText().length() < 15) {
            visor.setText(visor.getText() + numero);
        }
    }

    private static void adicionarVirgula() {

        if (novoNumero) {
            visor.setText("0,");
            novoNumero = false;
        } else if (!visor.getText().contains(",")) {
            visor.setText(visor.getText() + ",");
        }
    }

    private static void selecionarOperador(String novoOperador) {

        if (!operador.isEmpty() && !novoNumero) {
            calcularResultado();
        }

        primeiroNumero = obterValor();
        operador = novoOperador;
        novoNumero = true;
    }

    private static void calcularResultado() {

        if (operador.isEmpty() || novoNumero) {
            return;
        }

        double segundoNumero = obterValor();
        double resultado = 0;

        switch (operador) {

            case "+":
                resultado = primeiroNumero + segundoNumero;
                break;

            case "-":
                resultado = primeiroNumero - segundoNumero;
                break;

            case "×":
                resultado = primeiroNumero * segundoNumero;
                break;

            case "÷":

                if (segundoNumero == 0) {
                    visor.setText("Erro");
                    operador = "";
                    novoNumero = true;
                    return;
                }

                resultado = primeiroNumero / segundoNumero;
                break;
        }

        if (!Double.isFinite(resultado)) {
            visor.setText("Erro");
            operador = "";
            novoNumero = true;
            return;
        }

        visor.setText(formatar(resultado));

        primeiroNumero = resultado;
        operador = "";
        novoNumero = true;
    }

    private static void calcularPorcentagem() {

        double valor = obterValor();
        double resultado = valor / 100;

        visor.setText(formatar(resultado));
        novoNumero = true;
    }

    private static void apagarNumero() {

        if (novoNumero) {
            return;
        }

        String texto = visor.getText();

        if (texto.length() <= 1
                || (texto.length() == 2 && texto.startsWith("-"))) {

            visor.setText("0");

        } else {
            visor.setText(texto.substring(0, texto.length() - 1));
        }
    }

    private static void limpar() {

        visor.setText("0");
        primeiroNumero = 0;
        operador = "";
        novoNumero = true;
    }

    private static double obterValor() {

        return Double.parseDouble(
                visor.getText().replace(",", ".")
        );
    }

    private static String formatar(double valor) {

        return formato.format(valor);
    }
}
