package com.cyberhospital.estructuras.lineales;

import com.cyberhospital.estructuras.listas.NodoSimple;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class Cola<T> {
    private NodoSimple<T> frente;
    private NodoSimple<T> fondo;
    private int tamanio;

    public void enqueue(T dato) {
        NodoSimple<T> nuevo = new NodoSimple<>(dato);
        if (fondo == null) {
            frente = fondo = nuevo;
        } else {
            fondo.siguiente = nuevo;
            fondo = nuevo;
        }
        tamanio++;
    }

    public T dequeue() {
        if (frente == null) {
            throw new NoSuchElementException("Cola vacía");
        }
        T dato = frente.dato;
        frente = frente.siguiente;
        if (frente == null) {
            fondo = null;
        }
        tamanio--;
        return dato;
    }

    public T peek() {
        if (frente == null) {
            throw new NoSuchElementException("Cola vacía");
        }
        return frente.dato;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int getTamanio() {
        return tamanio;
    }

    public List<T> comoLista() {
        List<T> lista = new ArrayList<>();
        NodoSimple<T> actual = frente;
        while (actual != null) {
            lista.add(actual.dato);
            actual = actual.siguiente;
        }
        return lista;
    }

    public void reemplazar(List<T> datos) {
        frente = null;
        fondo = null;
        tamanio = 0;
        for (T dato : datos) {
            enqueue(dato);
        }
    }
}
