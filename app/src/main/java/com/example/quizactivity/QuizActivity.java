package com.example.quizactivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class QuizActivity extends AppCompatActivity {

    private TextView mQuestionTextView;
    private ImageView mQuestionImageView;
    private Button mTrueButton;
    private Button mFalseButton;
    private ImageButton mNextButton;
    private ImageButton mPrevButton;
    private Button mRestartButton;

    private Quiz mQuiz;
    private boolean mCurrentQuestionAnswered = false;
    private ArrayList<Boolean> mAnsweredQuestions;

    private static final String KEY_INDEX = "index";
    private static final String KEY_SCORE = "score";
    private static final String KEY_ANSWERED = "answered";
    private static final String KEY_CURRENT_ANSWERED = "current_answered";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        // Inicializar vistas
        mQuestionTextView = findViewById(R.id.question_text);
        mQuestionImageView = findViewById(R.id.question_image);
        mTrueButton = findViewById(R.id.true_button);
        mFalseButton = findViewById(R.id.false_button);
        mNextButton = findViewById(R.id.next_button);
        mPrevButton = findViewById(R.id.prev_button);
        mRestartButton = findViewById(R.id.restart_button);

        // Crear las preguntas, respuestas e imágenes
        ArrayList<String> questions = new ArrayList<>();
        questions.add("Canberra is the capital of Australia.");
        questions.add("The Pacific Ocean is larger than the Atlantic Ocean.");
        questions.add("The Suez Canal connects the Red Sea and the Mediterranean Sea.");
        questions.add("The Amazon River is the longest river in the world.");
        questions.add("Lake Baikal is the world's oldest and deepest freshwater lake.");

        ArrayList<Boolean> answers = new ArrayList<>();
        answers.add(true);   // Canberra es la capital de Australia
        answers.add(true);   // El Pacífico es más grande que el Atlántico
        answers.add(true);   // El Canal de Suez conecta el Mar Rojo y el Mediterráneo
        answers.add(false);  // El Nilo es el río más largo, no el Amazonas
        answers.add(true);   // El Lago Baikal es el más antiguo y profundo

        ArrayList<Integer> images = new ArrayList<>();
        images.add(R.drawable.australia);
        images.add(R.drawable.ocean);
        images.add(R.drawable.ocean);
        images.add(R.drawable.river);
        images.add(R.drawable.river);

        // Crear el quiz
        mQuiz = new Quiz(questions, answers, images);

        // Inicializar array de preguntas respondidas
        mAnsweredQuestions = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            mAnsweredQuestions.add(false);
        }

        // Restaurar estado si existe
        if (savedInstanceState != null) {
            int index = savedInstanceState.getInt(KEY_INDEX, 0);
            int score = savedInstanceState.getInt(KEY_SCORE, 0);
            mQuiz.restoreState(index, score);
            mCurrentQuestionAnswered = savedInstanceState.getBoolean(KEY_CURRENT_ANSWERED, false);

            // Restaurar array de preguntas respondidas
            boolean[] answeredArray = savedInstanceState.getBooleanArray(KEY_ANSWERED);
            if (answeredArray != null) {
                mAnsweredQuestions.clear();
                for (boolean answered : answeredArray) {
                    mAnsweredQuestions.add(answered);
                }
            }
        }

        // Configurar listeners para los botones True/False
        mTrueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnswer(true);
            }
        });

        mFalseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnswer(false);
            }
        });

        // Configurar listener para el botón Next
        mNextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mQuiz.moveNext();
                mCurrentQuestionAnswered = false;
                updateQuestion();
            }
        });

        // Configurar listener para el botón Previous
        mPrevButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mQuiz.movePrevious()) {
                    mCurrentQuestionAnswered = mAnsweredQuestions.get(mQuiz.getCurrentIndex());
                    updateQuestion();
                }
            }
        });

        // Configurar listener para el botón Restart
        mRestartButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                restartQuiz();
            }
        });

        // Listener para hacer clic en la pregunta para ir a la siguiente
        mQuestionTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mQuiz.hasNext()) {
                    mQuiz.moveNext();
                    mCurrentQuestionAnswered = false;
                    updateQuestion();
                }
            }
        });

        // Mostrar la primera pregunta
        updateQuestion();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_INDEX, mQuiz.getCurrentIndex());
        outState.putInt(KEY_SCORE, mQuiz.getScore());
        outState.putBoolean(KEY_CURRENT_ANSWERED, mCurrentQuestionAnswered);

        // Guardar array de preguntas respondidas
        boolean[] answeredArray = new boolean[mAnsweredQuestions.size()];
        for (int i = 0; i < mAnsweredQuestions.size(); i++) {
            answeredArray[i] = mAnsweredQuestions.get(i);
        }
        outState.putBooleanArray(KEY_ANSWERED, answeredArray);
    }

    private void updateQuestion() {
        String question = mQuiz.getCurrentQuestion();

        if (question != null) {
            // Mostrar pregunta actual
            mQuestionTextView.setText(question);

            // Mostrar imagen correspondiente
            Integer imageResId = mQuiz.getCurrentImageResId();
            if (imageResId != null) {
                mQuestionImageView.setImageResource(imageResId);
                mQuestionImageView.setVisibility(View.VISIBLE);
            } else {
                mQuestionImageView.setVisibility(View.GONE);
            }

            // Actualizar estado de botones True/False
            int currentIndex = mQuiz.getCurrentIndex();
            if (currentIndex < mAnsweredQuestions.size() && mAnsweredQuestions.get(currentIndex)) {
                // Esta pregunta ya fue respondida, deshabilitar botones
                mTrueButton.setEnabled(false);
                mFalseButton.setEnabled(false);
                mCurrentQuestionAnswered = true;
            } else {
                // Esta pregunta no ha sido respondida, habilitar botones
                mTrueButton.setEnabled(true);
                mFalseButton.setEnabled(true);
                mCurrentQuestionAnswered = false;
            }

            // Mostrar botones de navegación, ocultar restart
            mNextButton.setVisibility(View.VISIBLE);
            mPrevButton.setVisibility(View.VISIBLE);
            mRestartButton.setVisibility(View.GONE);

            // Habilitar/deshabilitar botón Previous
            mPrevButton.setEnabled(mQuiz.getCurrentIndex() > 0);

        } else {
            // Quiz terminado
            showResults();
        }
    }

    private void checkAnswer(boolean userAnswer) {
        if (mCurrentQuestionAnswered) {
            // Ya respondió esta pregunta, no hacer nada
            return;
        }

        boolean isCorrect = mQuiz.submitAnswer(userAnswer);

        // Marcar esta pregunta como respondida
        int currentIndex = mQuiz.getCurrentIndex() - 1; // submitAnswer ya incrementó el índice
        if (currentIndex >= 0 && currentIndex < mAnsweredQuestions.size()) {
            mAnsweredQuestions.set(currentIndex, true);
        }

        mCurrentQuestionAnswered = true;

        // Mostrar feedback
        int messageResId = isCorrect ? R.string.correct_toast : R.string.incorrect_toast;
        Toast.makeText(this, messageResId, Toast.LENGTH_SHORT).show();

        // Deshabilitar botones True/False después de responder
        mTrueButton.setEnabled(false);
        mFalseButton.setEnabled(false);

        // Actualizar pregunta (automáticamente pasa a la siguiente o muestra resultados)
        updateQuestion();
    }

    private void showResults() {
        // Ocultar pregunta e imagen
        mQuestionTextView.setText(getString(R.string.quiz_finished, mQuiz.getScore(), mQuiz.getTotal()));
        mQuestionImageView.setVisibility(View.GONE);

        // Ocultar botones True/False y navegación
        mTrueButton.setVisibility(View.GONE);
        mFalseButton.setVisibility(View.GONE);
        mNextButton.setVisibility(View.GONE);
        mPrevButton.setVisibility(View.GONE);

        // Mostrar botón Restart
        mRestartButton.setVisibility(View.VISIBLE);
    }

    private void restartQuiz() {
        // Resetear el quiz
        mQuiz.reset();
        mCurrentQuestionAnswered = false;

        // Resetear array de preguntas respondidas
        for (int i = 0; i < mAnsweredQuestions.size(); i++) {
            mAnsweredQuestions.set(i, false);
        }

        // Mostrar botones True/False y navegación
        mTrueButton.setVisibility(View.VISIBLE);
        mFalseButton.setVisibility(View.VISIBLE);
        mTrueButton.setEnabled(true);
        mFalseButton.setEnabled(true);
        mNextButton.setVisibility(View.VISIBLE);
        mPrevButton.setVisibility(View.VISIBLE);

        // Ocultar botón Restart
        mRestartButton.setVisibility(View.GONE);

        // Mostrar imagen
        mQuestionImageView.setVisibility(View.VISIBLE);

        // Actualizar pregunta
        updateQuestion();
    }
}

