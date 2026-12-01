package com.cyberhospital.estructuras.listas;

public class ListaCircularDoble<T> {
    private NodoDoble<T> foco;
    private int tamanio;

    public void agregarDespuesDeFoco(T dato) {
        NodoDoble<T> nuevo = new NodoDoble<>(dato);
        if (foco == null) {
            nuevo.siguiente = nuevo;
            nuevo.anterior = nuevo;
            foco = nuevo;
        } else {
            NodoDoble<T> siguiente = foco.siguiente;
            nuevo.anterior = foco;
            nuevo.siguiente = siguiente;
            foco.siguiente = nuevo;
            siguiente.anterior = nuevo;
            foco = nuevo;
        }
        tamanio++;
    }

    public T eliminarFoco() {
        if (foco == null) {
            return null;
        }
        T dato = foco.dato;
        if (foco.siguiente == foco) {
            foco = null;
        } else {
            foco.anterior.siguiente = foco.siguiente;
            foco.siguiente.anterior = foco.anterior;
            foco = foco.siguiente;
        }
        tamanio--;
        return dato;
    }

    public T ciclarDerecha() {
        if (foco == null) {
            return null;
        }
        foco = foco.siguiente;
        return foco.dato;
    }

    public T ciclarIzquierda() {
        if (foco == null) {
            return null;
        }
        foco = foco.anterior;
        return foco.dato;
    }

    public T getFocoDato() {
        return foco == null ? null : foco.dato;
    }

    public boolean estaVacia() {
        return foco == null;
    }

    public int getTamanio() {
        return tamanio;
    }
}
