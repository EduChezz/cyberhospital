package com.cyberhospital.estructuras.listas;

public class ListaCircularSimple<T> {
    private NodoSimple<T> actual;
    private NodoSimple<T> inicio;
    private int tamanio;
    private boolean acabaDeCompletarVuelta;

    public void agregar(T dato) {
        NodoSimple<T> nuevo = new NodoSimple<>(dato);
        if (inicio == null) {
            inicio = nuevo;
            actual = nuevo;
            nuevo.siguiente = nuevo;
        } else {
            NodoSimple<T> ultimo = inicio;
            while (ultimo.siguiente != inicio) {
                ultimo = ultimo.siguiente;
            }
            ultimo.siguiente = nuevo;
            nuevo.siguiente = inicio;
        }
        tamanio++;
        acabaDeCompletarVuelta = false;
    }

    public void eliminar(T dato) {
        if (inicio == null || dato == null) {
            return;
        }
        NodoSimple<T> prev = inicio;
        while (prev.siguiente != inicio && !dato.equals(prev.siguiente.dato)) {
            prev = prev.siguiente;
        }
        if (tamanio == 1 && dato.equals(inicio.dato)) {
            inicio = null;
            actual = null;
            tamanio = 0;
            acabaDeCompletarVuelta = false;
            return;
        }
        if (!dato.equals(prev.siguiente.dato)) {
            return;
        }
        NodoSimple<T> borrado = prev.siguiente;
        prev.siguiente = borrado.siguiente;
        if (borrado == inicio) {
            inicio = borrado.siguiente;
        }
        if (borrado == actual) {
            actual = prev.siguiente;
        }
        tamanio--;
        acabaDeCompletarVuelta = false;
    }

    public T avanzar() {
        if (actual == null) {
            throw new java.util.NoSuchElementException("Rotación vacía");
        }
        actual = actual.siguiente;
        acabaDeCompletarVuelta = actual == inicio;
        return actual.dato;
    }

    public boolean completoVuelta() {
        return acabaDeCompletarVuelta;
    }

    public T getActual() {
        return actual == null ? null : actual.dato;
    }

    public int getTamanio() {
        return tamanio;
    }

    public boolean estaVacia() {
        return tamanio == 0;
    }
}
