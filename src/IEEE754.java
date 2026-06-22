import java.util.Locale;
import java.util.Scanner;

public class IEEE754 {

    // Estrutura para armazenar os campos do IEEE 754
    static class Representacao {
        String sinal;
        String expoente;
        String mantissa;
    }

    // Função que converte um número float para IEEE 754
    public static Representacao converter(float numero) {

        Representacao r = new Representacao();

        // 1. DEFINIÇÃO DO SINAL

        r.sinal = numero < 0 ? "1" : "0";

        numero = Math.abs(numero);

        // CASO ESPECIAL: ZERO

        if (numero == 0) {
            r.expoente = "00000000";
            r.mantissa = "00000000000000000000000";
            return r;
        }

        // 2. SEPARAÇÃO DAS PARTES

        int parteInteira = (int) numero;
        double parteDecimal = numero - parteInteira;

        // Conversão da parte inteira para binário
        String binInteira = Integer.toBinaryString(parteInteira);

        // Conversão da parte fracionária para binário
        StringBuilder binFracao = new StringBuilder();

        double tempDecimal = parteDecimal;

        // Geramos vários bits para garantir precisão
        for (int i = 0; i < 50; i++) {

            tempDecimal *= 2;

            if (tempDecimal >= 1) {
                binFracao.append("1");
                tempDecimal -= 1;
            } else {
                binFracao.append("0");
            }
        }

        // 3. NORMALIZAÇÃO

        int expoente = 0;

        String mantissaCompleta = "";

        // Caso número maior ou igual a 1
        if (parteInteira > 0) {

            expoente = binInteira.length() - 1;

            mantissaCompleta =
                    binInteira.substring(1)
                            + binFracao.toString();

        } else {

            // Caso número menor que 1
            int primeiroUm = binFracao.indexOf("1");

            if (primeiroUm != -1) {

                expoente = -(primeiroUm + 1);

                mantissaCompleta =
                        binFracao.substring(primeiroUm + 1);

            } else {

                // Caso extremo/subnormal
                expoente = -127;
            }
        }

        // 4. EXPOENTE COM BIAS

        int expoenteComBias = expoente + 127;

        r.expoente =
                String.format("%8s",
                                Integer.toBinaryString(expoenteComBias))
                        .replace(' ', '0');

        // 5. AJUSTE DA MANTISSA

        if (mantissaCompleta.length() < 23) {

            r.mantissa =
                    String.format("%-23s",
                                    mantissaCompleta)
                            .replace(' ', '0');

        } else {

            // Truncamento da mantissa
            r.mantissa =
                    mantissaCompleta.substring(0, 23);
        }

        return r;
    }

    public static void main(String[] args) {

        Scanner scanner =
                new Scanner(System.in)
                        .useLocale(Locale.US);

        System.out.println("======================================");
        System.out.println(" CALCULADORA IEEE 754 - 32 BITS ");
        System.out.println("======================================");

        // ENTRADA DOS NÚMEROS

        System.out.print("Digite o primeiro número: ");
        float num1 = scanner.nextFloat();

        System.out.print("Digite o segundo número: ");
        float num2 = scanner.nextFloat();

        // ESCOLHA DA OPERAÇÃO

        System.out.print("Escolha a operação (+ ou -): ");
        char operacao = scanner.next().charAt(0);

        // CONVERSÃO DOS NÚMEROS

        Representacao r1 = converter(num1);
        Representacao r2 = converter(num2);


        // EXIBIÇÃO DOS NÚMEROS

        System.out.println("\n======================================");
        System.out.println(" REPRESENTAÇÃO IEEE 754 ");
        System.out.println("======================================");

        System.out.printf("\nNúmero 1: %f\n", num1);
        System.out.printf("Sinal: %s\n", r1.sinal);
        System.out.printf("Expoente: %s\n", r1.expoente);
        System.out.printf("Mantissa: %s\n", r1.mantissa);

        System.out.printf("\nNúmero 2: %f\n", num2);
        System.out.printf("Sinal: %s\n", r2.sinal);
        System.out.printf("Expoente: %s\n", r2.expoente);
        System.out.printf("Mantissa: %s\n", r2.mantissa);

        // REALIZAÇÃO DA OPERAÇÃO

        float resultado;

        if (operacao == '-') {
            resultado = num1 - num2;
        } else {
            resultado = num1 + num2;
        }

        // CONVERSÃO DO RESULTADO

        Representacao rResultado = converter(resultado);

        // EXIBIÇÃO DO RESULTADO

        System.out.println("\n======================================");
        System.out.println(" RESULTADO DA OPERAÇÃO ");
        System.out.println("======================================");

        System.out.println("Resultado decimal: " + resultado);

        System.out.println("\nResultado em IEEE 754:");

        System.out.printf("Sinal: %s\n", rResultado.sinal);
        System.out.printf("Expoente: %s\n", rResultado.expoente);
        System.out.printf("Mantissa: %s\n", rResultado.mantissa);

        // COMPARAÇÃO COM A LINGUAGEM

        float resultadoNativo;

        if (operacao == '-') {
            resultadoNativo = num1 - num2;
        } else {
            resultadoNativo = num1 + num2;
        }

        System.out.println("\n======================================");
        System.out.println(" COMPARAÇÃO ");
        System.out.println("======================================");

        System.out.println("Resultado nativo da linguagem: "
                + resultadoNativo);

        System.out.println("Resultado da calculadora: "
                + resultado);

        if (resultado == resultadoNativo) {

            System.out.println(
                    "Os resultados coincidem."
            );

        } else {

            System.out.println(
                    "Os resultados são diferentes."
            );
        }

    }
}