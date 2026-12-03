package com.example.proj.observers;

import com.example.proj.model.Node;

public interface Subject {
    void attach(Observer o);
    void detach(Observer o);
    void notifyObservers(Node news);
}
