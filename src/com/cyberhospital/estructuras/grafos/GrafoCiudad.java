package com.cyberhospital.estructuras.grafos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;

public class GrafoCiudad {
    private final Map<VerticeDistrito, List<AristaRuta>> adyacencia = new LinkedHashMap<>();
    private int ultimaDistancia = -1;

    public void agregarVertice(VerticeDistrito v) {
        adyacencia.putIfAbsent(v, new ArrayList<>());
    }

    public void agregarArista(VerticeDistrito origen, VerticeDistrito destino, int peso) {
        if (origen == null || destino == null) {
            throw new IllegalArgumentException("Los extremos de una ruta son obligatorios.");
        }
        if (peso < 0) {
            throw new IllegalArgumentException("El peso de una ruta no puede ser negativo.");
        }
        agregarVertice(origen);
        agregarVertice(destino);
        adyacencia.get(origen).add(new AristaRuta(origen, destino, peso));
    }

    public void agregarAristaBidireccional(VerticeDistrito a, VerticeDistrito b, int peso) {
        agregarArista(a, b, peso);
        agregarArista(b, a, peso);
    }

    public static GrafoCiudad construirGrafoPredeterminado() {
        GrafoCiudad grafo = new GrafoCiudad();
        VerticeDistrito central = new VerticeDistrito("HC", "Hospital Central", true);
        VerticeDistrito norte = new VerticeDistrito("DN", "Distrito Norte", false);
        VerticeDistrito sur = new VerticeDistrito("DS", "Distrito Sur", false);
        VerticeDistrito industrial = new VerticeDistrito("ZI", "Zona Industrial", false);
        VerticeDistrito residencial = new VerticeDistrito("ZR", "Zona Residencial", false);
        VerticeDistrito clinica = new VerticeDistrito("CA", "Clínica Aliada", true);
        grafo.agregarAristaBidireccional(central, norte, 5);
        grafo.agregarAristaBidireccional(norte, industrial, 3);
        grafo.agregarAristaBidireccional(central, industrial, 20);
        grafo.agregarAristaBidireccional(central, sur, 8);
        grafo.agregarAristaBidireccional(sur, residencial, 4);
        grafo.agregarAristaBidireccional(residencial, clinica, 4);
        return grafo;
    }

    public VerticeDistrito buscar(String id) {
        for (VerticeDistrito v : adyacencia.keySet()) {
            if (v.getId().equals(id)) {
                return v;
            }
        }
        return null;
    }

    public List<VerticeDistrito> obtenerVertices() {
        return List.copyOf(adyacencia.keySet());
    }

    public List<AristaRuta> obtenerAristas() {
        List<AristaRuta> aristas = new ArrayList<>();
        for (List<AristaRuta> salientes : adyacencia.values()) {
            aristas.addAll(salientes);
        }
        return List.copyOf(aristas);
    }

    public List<VerticeDistrito> distritosNoMedicos() {
        List<VerticeDistrito> lista = new ArrayList<>();
        for (VerticeDistrito v : adyacencia.keySet()) {
            if (!v.isEsCentroMedico() && !"ACC".equals(v.getId())) {
                lista.add(v);
            }
        }
        return lista;
    }

    public VerticeDistrito colocarAccidente(VerticeDistrito distrito) {
        quitarVertice("ACC");
        VerticeDistrito accidente = new VerticeDistrito("ACC", "Accidente", false);
        agregarAristaBidireccional(distrito, accidente, 2);
        return accidente;
    }

    public void quitarVertice(String id) {
        VerticeDistrito v = buscar(id);
        if (v == null) {
            return;
        }
        adyacencia.remove(v);
        for (List<AristaRuta> aristas : adyacencia.values()) {
            aristas.removeIf(a -> a.getDestino().equals(v) || a.getOrigen().equals(v));
        }
    }

    public int getUltimaDistancia() {
        return ultimaDistancia;
    }

    public List<VerticeDistrito> rutaMasRapida(VerticeDistrito origen, VerticeDistrito destino) {
        ultimaDistancia = -1;
        if (origen == null || destino == null || !adyacencia.containsKey(origen) || !adyacencia.containsKey(destino)) {
            return List.of();
        }
        Map<VerticeDistrito, Integer> dist = new HashMap<>();
        Map<VerticeDistrito, VerticeDistrito> previo = new HashMap<>();
        for (VerticeDistrito v : adyacencia.keySet()) {
            dist.put(v, Integer.MAX_VALUE);
        }
        dist.put(origen, 0);
        PriorityQueue<int[]> cola = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        Map<VerticeDistrito, Integer> indice = new HashMap<>();
        List<VerticeDistrito> orden = new ArrayList<>(adyacencia.keySet());
        for (int i = 0; i < orden.size(); i++) {
            indice.put(orden.get(i), i);
        }
        cola.add(new int[] {0, indice.get(origen)});
        Map<VerticeDistrito, Boolean> asentado = new HashMap<>();
        while (!cola.isEmpty()) {
            int[] estado = cola.poll();
            VerticeDistrito actual = orden.get(estado[1]);
            if (estado[0] != dist.get(actual) || asentado.put(actual, true) != null) {
                continue;
            }
            if (actual.equals(destino)) {
                break;
            }
            for (AristaRuta arista : adyacencia.getOrDefault(actual, List.of())) {
                VerticeDistrito vecino = arista.getDestino();
                int propuesta = estado[0] + arista.getPesoMinutos();
                if (propuesta < dist.get(vecino)) {
                    dist.put(vecino, propuesta);
                    previo.put(vecino, actual);
                    cola.add(new int[] {propuesta, indice.get(vecino)});
                }
            }
        }
        if (dist.get(destino) == Integer.MAX_VALUE) {
            return List.of();
        }
        ultimaDistancia = dist.get(destino);
        List<VerticeDistrito> ruta = new ArrayList<>();
        VerticeDistrito cursor = destino;
        while (cursor != null) {
            ruta.add(cursor);
            cursor = previo.get(cursor);
        }
        Collections.reverse(ruta);
        return ruta;
    }

    public VerticeDistrito hospitalMasCercano(VerticeDistrito origen) {
        return hospitalMasCercano(origen, null);
    }

    public VerticeDistrito hospitalMasCercano(VerticeDistrito origen, VerticeDistrito excluir) {
        if (origen == null || !adyacencia.containsKey(origen)) {
            return null;
        }
        Queue<VerticeDistrito> cola = new LinkedList<>();
        Map<VerticeDistrito, Boolean> visitado = new HashMap<>();
        cola.add(origen);
        visitado.put(origen, true);
        while (!cola.isEmpty()) {
            VerticeDistrito actual = cola.poll();
            for (AristaRuta arista : adyacencia.getOrDefault(actual, List.of())) {
                VerticeDistrito vecino = arista.getDestino();
                if (visitado.containsKey(vecino)) {
                    continue;
                }
                visitado.put(vecino, true);
                if (vecino.isEsCentroMedico() && !vecino.equals(excluir)) {
                    return vecino;
                }
                cola.add(vecino);
            }
        }
        return null;
    }
}
