package com.example.projetws;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.projetws.adapter.EtudiantAdapter;
import com.example.projetws.beans.Etudiant;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EtudiantAdapter adapter;
    private List<Etudiant> etudiantList = new ArrayList<>();
    private RequestQueue requestQueue;
    private FloatingActionButton fab;

    private static final String loadUrl = "http://10.0.2.2/lab9mob/ws/loadEtudiant.php";
    private static final String deleteUrl = "http://10.0.2.2/lab9mob/ws/deleteEtudiant.php";
    private static final String updateUrl = "http://10.0.2.2/lab9mob/ws/updateEtudiant.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        fab = findViewById(R.id.fab);
        requestQueue = Volley.newRequestQueue(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EtudiantAdapter(this, etudiantList, this::showOptionsDialog);
        recyclerView.setAdapter(adapter);

        fab.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddEtudiant.class));
        });

        loadEtudiants();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEtudiants();
    }

    private void loadEtudiants() {
        StringRequest request = new StringRequest(Request.Method.POST, loadUrl,
                response -> {
                    Log.d("LOAD", response);
                    Type type = new TypeToken<Collection<Etudiant>>(){}.getType();
                    Collection<Etudiant> etudiants = new Gson().fromJson(response, type);
                    etudiantList.clear();
                    etudiantList.addAll(etudiants);
                    adapter.notifyDataSetChanged();
                },
                error -> Log.e("LOAD", "Erreur : " + error.getMessage()));
        requestQueue.add(request);
    }

    private void showOptionsDialog(Etudiant etudiant) {
        String[] options = {"Modifier", "Supprimer"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Options pour " + etudiant.getNom());
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                showUpdateDialog(etudiant);
            } else {
                showDeleteConfirmation(etudiant);
            }
        });
        builder.show();
    }

    private void showDeleteConfirmation(Etudiant etudiant) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Voulez-vous vraiment supprimer " + etudiant.getNom() + " ?")
                .setPositiveButton("Oui", (dialog, which) -> deleteEtudiant(etudiant))
                .setNegativeButton("Non", null)
                .show();
    }

    private void deleteEtudiant(Etudiant etudiant) {
        StringRequest request = new StringRequest(Request.Method.POST, deleteUrl,
                response -> {
                    Toast.makeText(this, "Supprimé avec succès", Toast.LENGTH_SHORT).show();
                    loadEtudiants();
                },
                error -> Log.e("DELETE", "Erreur : " + error.getMessage())) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(etudiant.getId()));
                return params;
            }
        };
        requestQueue.add(request);
    }

    private void showUpdateDialog(Etudiant etudiant) {
        View view = LayoutInflater.from(this).inflate(R.layout.activity_add_etudiant, null);
        EditText nom = view.findViewById(R.id.nom);
        EditText prenom = view.findViewById(R.id.prenom);
        Spinner ville = view.findViewById(R.id.ville);
        RadioButton m = view.findViewById(R.id.m);
        RadioButton f = view.findViewById(R.id.f);
        view.findViewById(R.id.add).setVisibility(View.GONE);

        nom.setText(etudiant.getNom());
        prenom.setText(etudiant.getPrenom());
        if (etudiant.getSexe().equalsIgnoreCase("homme")) m.setChecked(true);
        else f.setChecked(true);

        new AlertDialog.Builder(this)
                .setTitle("Modifier Étudiant")
                .setView(view)
                .setPositiveButton("Mettre à jour", (dialog, which) -> {
                    etudiant.setNom(nom.getText().toString());
                    etudiant.setPrenom(prenom.getText().toString());
                    etudiant.setVille(ville.getSelectedItem().toString());
                    etudiant.setSexe(m.isChecked() ? "homme" : "femme");
                    updateEtudiant(etudiant);
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void updateEtudiant(Etudiant etudiant) {
        StringRequest request = new StringRequest(Request.Method.POST, updateUrl,
                response -> {
                    Toast.makeText(this, "Modifié avec succès", Toast.LENGTH_SHORT).show();
                    loadEtudiants();
                },
                error -> Log.e("UPDATE", "Erreur : " + error.getMessage())) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(etudiant.getId()));
                params.put("nom", etudiant.getNom());
                params.put("prenom", etudiant.getPrenom());
                params.put("ville", etudiant.getVille());
                params.put("sexe", etudiant.getSexe());
                return params;
            }
        };
        requestQueue.add(request);
    }
}