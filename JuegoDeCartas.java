import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class JuegoDeCartas {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int numJugadores = 0;

        System.out.println("--- SIMULADOR DE JUEGO DE CARTAS ---");
        while (numJugadores < 2 || numJugadores > 4) {
            System.out.print("Ingresa la cantidad de jugadores (2 a 4): ");
            try {
                numJugadores = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Por favor, ingresa un número válido.");
            }
        }

        Juego juego = new Juego(numJugadores);
        juego.iniciarJuego();
        scanner.close();
    }

    // --- CLASE CARTA ---
    static class Carta {
        String nombre;
        int valor;

        public Carta(String nombre, int valor) {
            this.nombre = nombre;
            this.valor = valor;
        }

        @Override
        public String toString() {
            return nombre + "(v:" + valor + ")";
        }
    }

    // --- CLASE JUGADOR ---
    static class Jugador {
        int id;
        List<Carta> mazoInicial = new ArrayList<>();
        List<Carta> pilaVictoria = new ArrayList<>();

        public Jugador(int id) {
            this.id = id;
        }

        public List<Carta> jugarCartas(int cantidad) {
            List<Carta> jugadas = new ArrayList<>();
            for (int i = 0; i < cantidad; i++) {
                if (!mazoInicial.isEmpty()) {
                    jugadas.add(mazoInicial.remove(0)); // Saca de la parte superior (índice 0)
                }
            }
            return jugadas;
        }

        public void ganarCartas(List<Carta> cartas) {
            pilaVictoria.addAll(cartas);
        }
    }

    // --- CLASE JUEGO ---
    static class Juego {
        List<Carta> mazoReserva = new ArrayList<>();
        List<Jugador> jugadores = new ArrayList<>();
        int numJugadores;

        public Juego(int numJugadores) {
            this.numJugadores = numJugadores;
            for (int i = 1; i <= numJugadores; i++) {
                jugadores.add(new Jugador(i));
            }
            inicializarMazo();
        }

        private void inicializarMazo() {
            String[] palos = {"♥", "♦", "♣", "♠"};
            String[] rangos = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"};
            int[] valores = {2, 3, 4, 5, 6, 7, 8, 9, 10, 10, 10, 10, 10};

            // 2 Barajas estándar = 104 cartas
            for (int baraja = 0; baraja < 2; baraja++) {
                for (int p = 0; p < palos.length; p++) {
                    for (int r = 0; r < rangos.length; r++) {
                        mazoReserva.add(new Carta(rangos[r] + palos[p], valores[r]));
                    }
                }
            }
            Collections.shuffle(mazoReserva);
        }

        public void iniciarJuego() {
            repartirCartas();
            
            // Patrón de incremento de cartas (Rondas 1 a 12)
            int[] patron = {1, 2, 3, 1, 2, 3, 1, 2, 3, 1, 2, 3};

            for (int ronda = 0; ronda < 12; ronda++) {
                System.out.println("\n=== RONDA " + (ronda + 1) + " (Cartas a jugar: " + patron[ronda] + ") ===");
                jugarRonda(jugadores, patron[ronda]);
            }

            determinarGanadorFinal();
        }

        private void repartirCartas() {
            System.out.println("\nRepartiendo 24 cartas a cada jugador...");
            // Repartir 24 cartas a cada jugador de izquierda a derecha
            for (int i = 0; i < 24; i++) {
                for (Jugador j : jugadores) {
                    j.mazoInicial.add(mazoReserva.remove(0));
                }
            }
            System.out.println("Cartas restantes en la reserva: " + mazoReserva.size());
        }

        private void jugarRonda(List<Jugador> participantes, int numCartas) {
            List<Carta> pozoMesa = new ArrayList<>();
            Map<Jugador, Integer> sumas = new HashMap<>();

            // Cada jugador juega sus cartas
            for (Jugador j : participantes) {
                List<Carta> jugadas = j.jugarCartas(numCartas);
                pozoMesa.addAll(jugadas);
                
                int suma = 0;
                for (Carta c : jugadas) suma += c.valor;
                sumas.put(j, suma);
                
                System.out.println("Jugador " + j.id + " juega: " + jugadas + " -> Suma: " + suma);
            }

            resolverEmpatesDeRonda(participantes, sumas, pozoMesa);
        }

        private void resolverEmpatesDeRonda(List<Jugador> participantes, Map<Jugador, Integer> sumas, List<Carta> pozoMesa) {
            int maxSuma = -1;
            for (int s : sumas.values()) {
                if (s > maxSuma) maxSuma = s;
            }

            List<Jugador> empatados = new ArrayList<>();
            for (Map.Entry<Jugador, Integer> entry : sumas.entrySet()) {
                if (entry.getValue() == maxSuma) {
                    empatados.add(entry.getKey());
                }
            }

            if (empatados.size() == 1) {
                Jugador ganadorRonda = empatados.get(0);
                ganadorRonda.ganarCartas(pozoMesa);
                System.out.println(">>> ¡Jugador " + ganadorRonda.id + " GANA la ronda y se lleva " + pozoMesa.size() + " cartas!");
            } else {
                System.out.println("--- ¡EMPATE EN LA RONDA entre los jugadores: " + obtenerIds(empatados) + "! Iniciando muerte súbita (1 carta). ---");
                Map<Jugador, Integer> nuevasSumas = new HashMap<>();
                
                for (Jugador j : empatados) {
                    // Si se acaba la reserva por alguna rareza matemática en múltiples empates
                    if (mazoReserva.isEmpty()) {
                        System.out.println("Alerta: Mazo de reserva vacío durante empate de ronda. No se puede continuar el desempate.");
                        nuevasSumas.put(j, 0); 
                        continue;
                    }
                    Carta extra = mazoReserva.remove(0);
                    pozoMesa.add(extra);
                    nuevasSumas.put(j, extra.valor);
                    System.out.println("Jugador " + j.id + " saca carta de desempate: " + extra + " -> Valor: " + extra.valor);
                }
                // Llamada recursiva hasta que alguien gane
                resolverEmpatesDeRonda(empatados, nuevasSumas, pozoMesa);
            }
        }

        private void determinarGanadorFinal() {
            System.out.println("\n==================================");
            System.out.println("=== FIN DE LAS 12 RONDAS ===");
            System.out.println("==================================");
            
            int maxCartas = -1;
            Map<Jugador, Integer> conteoFinal = new HashMap<>();
            
            for (Jugador j : jugadores) {
                int total = j.pilaVictoria.size();
                conteoFinal.put(j, total);
                System.out.println("Jugador " + j.id + " acumuló: " + total + " cartas en su pila de victoria.");
                if (total > maxCartas) maxCartas = total;
            }

            List<Jugador> empatadosFinales = new ArrayList<>();
            List<Jugador> eliminados = new ArrayList<>();
            
            for (Jugador j : jugadores) {
                if (conteoFinal.get(j) == maxCartas) {
                    empatadosFinales.add(j);
                } else {
                    eliminados.add(j);
                }
            }

            if (empatadosFinales.size() == 1) {
                System.out.println("\n🏆 ¡EL GANADOR ABSOLUTO ES EL JUGADOR " + empatadosFinales.get(0).id + " con " + maxCartas + " cartas! 🏆");
            } else {
                System.out.println("\n¡EMPATE FINAL entre los jugadores: " + obtenerIds(empatadosFinales) + " con " + maxCartas + " cartas!");
                ejecutarDesempateFinal(empatadosFinales, eliminados);
            }
        }

        private void ejecutarDesempateFinal(List<Jugador> empatados, List<Jugador> eliminados) {
            System.out.println("\n--- INICIANDO DESEMPATE FINAL (5 CARTAS) ---");
            
            // Verificar si hay suficientes cartas en la reserva (5 por cada jugador empatado)
            int cartasNecesarias = empatados.size() * 5;
            if (mazoReserva.size() < cartasNecesarias) {
                System.out.println("No hay suficientes cartas en la reserva (" + mazoReserva.size() + "). Reciclando cartas de jugadores eliminados...");
                for (Jugador eliminado : eliminados) {
                    mazoReserva.addAll(eliminado.pilaVictoria);
                    eliminado.pilaVictoria.clear();
                }
                Collections.shuffle(mazoReserva);
                System.out.println("Cartas en reserva después de reciclar: " + mazoReserva.size());
            }

            Map<Jugador, Integer> sumasFinales = new HashMap<>();
            
            for (Jugador j : empatados) {
                int suma = 0;
                List<Carta> cartasDesempate = new ArrayList<>();
                for (int i = 0; i < 5; i++) {
                    if (!mazoReserva.isEmpty()) {
                        Carta c = mazoReserva.remove(0);
                        cartasDesempate.add(c);
                        suma += c.valor;
                    }
                }
                sumasFinales.put(j, suma);
                System.out.println("Jugador " + j.id + " saca 5 cartas: " + cartasDesempate + " -> Suma final: " + suma);
            }

            // Evaluar ganador del desempate
            int maxSuma = -1;
            for (int s : sumasFinales.values()) {
                if (s > maxSuma) maxSuma = s;
            }

            List<Jugador> nuevosEmpatados = new ArrayList<>();
            for (Map.Entry<Jugador, Integer> entry : sumasFinales.entrySet()) {
                if (entry.getValue() == maxSuma) {
                    nuevosEmpatados.add(entry.getKey());
                }
            }

            if (nuevosEmpatados.size() == 1) {
                System.out.println("\n🏆 ¡EL GANADOR DEL DESEMPATE Y DEL JUEGO ES EL JUGADOR " + nuevosEmpatados.get(0).id + "! 🏆");
            } else {
                System.out.println("El empate persiste. Repitiendo proceso de desempate final...");
                ejecutarDesempateFinal(nuevosEmpatados, eliminados);
            }
        }

        private String obtenerIds(List<Jugador> lista) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < lista.size(); i++) {
                sb.append(lista.get(i).id);
                if (i < lista.size() - 1) sb.append(", ");
            }
            return sb.toString();
        }
    }
}