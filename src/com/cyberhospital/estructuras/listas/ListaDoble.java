package com.cyberhospital.estructuras.listas;

public class ListaDoble<T> {
    private NodoDoble<T> cabeza;
    private NodoDoble<T> cola;
    private NodoDoble<T> cursor;
    private int tamanio;

    public void agregarAlFinal(T dato) {
        NodoDoble<T> nuevo = new NodoDoble<>(dato);
        if (cabeza == null) {
            cabeza = cola = nuevo;
        } else {
            cola.siguiente = nuevo;
            nuevo.anterior = cola;
            cola = nuevo;
        }
        cursor = nuevo;
        tamanio++;
    }

    public boolean navegarAtras() {
        if (cursor == null || cursor.anterior == null) {
            return false;
        }
        cursor = cursor.anterior;
        return true;
    }

    public boolean navegarAdelante() {
        if (cursor == null || cursor.siguiente == null) {
            return false;
        }
        cursor = cursor.siguiente;
        return true;
    }

    public T getDatoCursor() {
        return cursor == null ? null : cursor.dato;
    }

    public int getTamanio() {
        return tamanio;
    }
}
