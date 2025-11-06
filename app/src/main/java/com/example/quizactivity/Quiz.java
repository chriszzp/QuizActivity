package com.example.quizactivity;

import java.util.ArrayList;

/**
 * Clase Quiz simple: recibe en el constructor un ArrayList de preguntas (String),
 * un ArrayList de respuestas (Boolean) y un ArrayList de IDs de recursos de imagen.
 */
public class Quiz {
    private final ArrayList<String> questions;
    private final ArrayList<Boolean> answers;
    private final ArrayList<Integer> imageResIds; // IDs de recursos de imagen
    private int currentIndex = 0;
    private int score = 0;

    public Quiz(ArrayList<String> questions, ArrayList<Boolean> answers, ArrayList<Integer> imageResIds) {
        if (questions == null || answers == null || imageResIds == null) {
            throw new IllegalArgumentException("questions, answers and imageResIds must not be null");
        }
        if (questions.size() != answers.size() || questions.size() != imageResIds.size()) {
            throw new IllegalArgumentException("questions, answers and imageResIds must have the same size");
        }
        this.questions = new ArrayList<>(questions);
        this.answers = new ArrayList<>(answers);
        this.imageResIds = new ArrayList<>(imageResIds);
    }

    public String getCurrentQuestion() {
        if (currentIndex < questions.size()) {
            return questions.get(currentIndex);
        }
        return null;
    }

    public Integer getCurrentImageResId() {
        if (currentIndex < imageResIds.size()) {
            return imageResIds.get(currentIndex);
        }
        return null;
    }

    public boolean submitAnswer(boolean userAnswer) {
        if (currentIndex >= answers.size()) {
            return false;
        }
        boolean correct = answers.get(currentIndex) == userAnswer;
        if (correct) score++;
        currentIndex++;
        return correct;
    }

    // Avanza una pregunta sin afectar la puntuación (para NEXT sin responder)
    public boolean moveNext() {
        if (currentIndex < questions.size() - 1) {
            currentIndex++;
            return true;
        }
        // Si estamos en la última pregunta, avanzar hará que getCurrentQuestion() devuelva null
        if (currentIndex == questions.size() - 1) {
            currentIndex++;
            return true;
        }
        return false;
    }

    // Retrocede una pregunta sin afectar la puntuación
    public boolean movePrevious() {
        if (currentIndex > 0) {
            currentIndex--;
            return true;
        }
        return false;
    }

    public boolean hasNext() {
        return currentIndex < questions.size();
    }

    public int getScore() {
        return score;
    }

    public int getTotal() {
        return questions.size();
    }

    public void reset() {
        currentIndex = 0;
        score = 0;
    }

    // Get current index (útil para guardar estado)
    public int getCurrentIndex() {
        return currentIndex;
    }

    // Restaurar estado del quiz (índice y puntuación)
    public void restoreState(int currentIndex, int score) {
        if (currentIndex < 0) currentIndex = 0;
        if (currentIndex > questions.size()) currentIndex = questions.size();
        this.currentIndex = currentIndex;
        this.score = Math.max(0, Math.min(score, questions.size()));
    }
}
