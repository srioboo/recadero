/*
 * EJEMPLO: Modernización de Fragments
 *
 * Cambios principales:
 * - ViewBinding en lugar de findViewById
 * - Modern Fragment lifecycle
 * - Coroutines para operaciones async
 * - onViewCreated en lugar de onCreateView para lógica
 */

package org.sirantar.recadero.vistas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import org.sirantar.recadero.databinding.FragmentListaCompraBinding
import org.sirantar.recadero.databinding.ItemProductoBinding
import org.sirantar.recadero.modelo.db.ProductoEntity
import org.sirantar.recadero.control.viewmodel.ProductoViewModel

/**
 * Fragment moderno usando ViewBinding
 */
class ListaCompraFragment : Fragment() {

    private var _binding: FragmentListaCompraBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProductoViewModel by viewModels()
    private lateinit var adapter: ProductoAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListaCompraBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        adapter = ProductoAdapter(
            onProductoClick = { producto ->
                showProductoDialog(producto)
            },
            onDeleteClick = { producto ->
                viewModel.deleteProducto(producto)
            },
            onSelectClick = { producto ->
                viewModel.updateProducto(producto.copy(seleccionado = !producto.seleccionado))
            }
        )

        binding.productosRecycler.adapter = adapter
    }

    private fun setupObservers() {
        // Observar cambios en la lista de productos
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.productosState.collect { state ->
                    when (state) {
                        is UiState.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                            binding.productosRecycler.visibility = View.GONE
                        }
                        is UiState.Success -> {
                            binding.progressBar.visibility = View.GONE
                            binding.productosRecycler.visibility = View.VISIBLE
                            adapter.submitList(state.data)
                        }
                        is UiState.Error -> {
                            binding.progressBar.visibility = View.GONE
                            binding.productosRecycler.visibility = View.GONE
                            Toast.makeText(
                                requireContext(),
                                "Error: ${state.exception.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        }

        // Observar errores
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.errorMessage.collect { message ->
                    if (message != null) {
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                        viewModel.clearError()
                    }
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.fabAgregarProducto.setOnClickListener {
            showAgregarProductoDialog()
        }

        binding.searchBar.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (!query.isNullOrEmpty()) {
                    viewModel.searchProductos(query)
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    viewModel.loadProductos()
                }
                return true
            }
        })
    }

    private fun showProductoDialog(producto: ProductoEntity) {
        // Mostrar diálogo para editar producto
    }

    private fun showAgregarProductoDialog() {
        // Mostrar diálogo para agregar nuevo producto
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

/**
 * RecyclerView Adapter moderno usando ListAdapter
 */
class ProductoAdapter(
    private val onProductoClick: (ProductoEntity) -> Unit,
    private val onDeleteClick: (ProductoEntity) -> Unit,
    private val onSelectClick: (ProductoEntity) -> Unit
) : ListAdapter<ProductoEntity, ProductoAdapter.ProductoViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val binding = ItemProductoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProductoViewHolder(private val binding: ItemProductoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(producto: ProductoEntity) {
            binding.apply {
                // Nombre y detalles
                nombreProducto.text = producto.nombre
                marcaProducto.text = "Marca: ${producto.marca}"
                precioProducto.text = "€${producto.precio}"
                tiendaProducto.text = producto.tienda

                // Checkbox para selección
                checkboxSeleccionado.isChecked = producto.seleccionado
                checkboxSeleccionado.setOnCheckedChangeListener { _, isChecked ->
                    onSelectClick(producto.copy(seleccionado = isChecked))
                }

                // Click listeners
                root.setOnClickListener { onProductoClick(producto) }
                buttonDelete.setOnClickListener { onDeleteClick(producto) }
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<ProductoEntity>() {
        override fun areItemsTheSame(oldItem: ProductoEntity, newItem: ProductoEntity) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: ProductoEntity, newItem: ProductoEntity) =
            oldItem == newItem
    }
}

// ============================================================
// LAYOUT XML con ViewBinding
// ============================================================

/*
<?xml version="1.0" encoding="utf-8"?>
<layout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto">

    <data>
        <variable
            name="viewModel"
            type="org.sirantar.recadero.control.viewmodel.ProductoViewModel" />
    </data>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">

        <com.google.android.material.appbarweb.AppBarLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content">

            <com.google.android.material.search.SearchView
                android:id="@+id/search_bar"
                android:layout_width="match_parent"
                android:layout_height="wrap_content" />
        </com.google.android.material.appbarweb.AppBarLayout>

        <ProgressBar
            android:id="@+id/progress_bar"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:visibility="gone" />

        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/productos_recycler"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager" />

        <com.google.android.material.floatingactionbutton.FloatingActionButton
            android:id="@+id/fab_agregar_producto"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_gravity="bottom|end"
            android:layout_margin="16dp"
            android:contentDescription="@string/agregar_producto"
            app:srcCompat="@android:drawable/ic_input_add" />
    </LinearLayout>
</layout>
*/

