package com.example.listadetareas;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.example.listadetareas.databinding.FragmentSecondBinding;

import java.util.Random;

/**
 * Segunda pantalla: motivación. La imagen se descarga desde una URL con Glide
 * y la frase se obtiene desde una API con Volley.
 */
public class SecondFragment extends Fragment {

    private static final String URL_FRASE = "https://dummyjson.com/quotes/random";
    private static final String URL_IMAGEN = "https://picsum.photos/seed/%d/800/450";
    private static final String TAG_REQUEST = "frase";

    private FragmentSecondBinding binding;
    private RequestQueue cola;
    private final Random random = new Random();

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentSecondBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cola = Volley.newRequestQueue(requireContext());

        binding.btnOtraFrase.setOnClickListener(v -> cargarContenido());
        // Se vuelve a la lista sacando esta pantalla de la pila (no se apila otra copia).
        binding.btnVolver.setOnClickListener(v ->
                NavHostFragment.findNavController(SecondFragment.this).popBackStack());

        cargarContenido();
    }

    private void cargarContenido() {
        cargarImagen();
        cargarFrase();
    }

    private void cargarImagen() {
        Glide.with(this)
                .load(String.format(URL_IMAGEN, random.nextInt(1000)))
                .placeholder(R.drawable.ic_checklist)
                .error(R.drawable.ic_empty)
                .centerCrop()
                .into(binding.ivMotivacion);
    }

    private void cargarFrase() {
        binding.tvFrase.setText(R.string.cargando);
        binding.tvAutor.setText("");

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL_FRASE, null,
                response -> {
                    if (binding == null) return;
                    binding.tvFrase.setText(getString(R.string.frase_formato, response.optString("quote")));
                    binding.tvAutor.setText(getString(R.string.autor_formato, response.optString("author")));
                },
                error -> {
                    if (binding == null) return;
                    binding.tvFrase.setText(R.string.error_red);
                    binding.tvAutor.setText("");
                });
        request.setTag(TAG_REQUEST);
        cola.add(request);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (cola != null) {
            cola.cancelAll(TAG_REQUEST);
            cola.stop();   // libera los hilos de Volley
            cola = null;
        }
        binding = null;
    }
}
