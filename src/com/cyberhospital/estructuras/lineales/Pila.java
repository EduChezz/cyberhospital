package com.cyberhospital.estructuras.lineales;

import com.cyberhospital.estructuras.listas.NodoSimple;

import java.util.ArrayList;
import java.util.EmptyStackException;
import java.util.List;

public class Pila<T> {
    private NodoSimple<T> tope;
    private int tamanio;

    public void push(T dato) {
        NodoSimple<T> nuevo = new NodoSimple<>(dato);
        nuevo.siguiente = tope;
        tope = nuevo;
        tamanio++;
    }

    public T pop() {
        if (tope == null) {
            throw new EmptyStackException();
        }
        T dato = tope.dato;
        tope = tope.siguiente;
        tamanio--;
        return dato;
    }

    public T peek() {
        if (tope == null) {
            throw new EmptyStackException();
        }
        return tope.dato;
    }

    public boolean estaVacia() {
        return tope == null;
    }

    public int getTamanio() {
        return tamanio;
    }

    public List<T> comoListaDesdeElTope() {
        List<T> lista = new ArrayList<>();
        NodoSimple<T> actual = tope;
        while (actual != null) {
            lista.add(actual.dato);
            actual = actual.siguiente;
        }
        return lista;
    }
}
