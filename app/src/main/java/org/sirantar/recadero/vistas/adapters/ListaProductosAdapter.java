package org.sirantar.recadero.vistas.adapters;

import android.app.FragmentManager;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnLongClickListener;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.Filter;
import android.widget.ImageView;
import android.widget.TextView;

import org.sirantar.recadero.R;
import org.sirantar.recadero.control.activity.ProductSelectionActivity;
import org.sirantar.recadero.modelo.bean.Productos;
import org.sirantar.recadero.utils.Utils;
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow;

import java.math.BigDecimal;
import java.util.ArrayList;

/**
 * Adaptador para las listas de productos
 *
 * @author salrio
 */
public class ListaProductosAdapter extends ArrayAdapter<Productos> {

    private final ArrayList<Productos> productosBackUp;
    public LayoutInflater inflator;
    // objetos y veriables
    private Context context;
    private ArrayList<Productos> productos;
    private DialogEditListaCompraRow dialogEdit;
    //control del checkeo de la lista
    //private final boolean[] mCheckedState;
    //SRN anulado ProductViewHolder productosHolder;
    private FragmentManager manager;
    //Al checkear un elemento
    private CompoundButton.OnCheckedChangeListener checkedChangeListener
            = new CompoundButton.OnCheckedChangeListener() {

        @Override
        public void onCheckedChanged(
                CompoundButton checkedButton, boolean isChecked) {

            //obteniendo por getTag evitamos errores en el check de la lista
            Productos pro = (Productos) checkedButton.getTag();
            pro.setSelected(isChecked);
        }

    };

    // constructor
    public ListaProductosAdapter(Context context, ArrayList<Productos> productos) {
        super(context, R.layout.productos_rowlayout, productos);
        this.context = context;
        this.productos = productos;
        this.productosBackUp = productos;//listado auxiliar de productos
        //this.mCheckedState = new boolean[productos.size()];
        inflator = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        View view = convertView;

        ProductViewHolder productosHolder = new ProductViewHolder();

        final Productos prod = ((Productos) getItem(position));

        // verificamos que converView no es null
        if (convertView == null) {
            // Es una nueva vista inflamos el nuevo layout
            //inflator = (LayoutInflater) context
            //		.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            view = inflator.inflate(R.layout.productos_rowlayout, null);

            // Rellenamos el layout con los valores correctos
            final TextView name = (TextView) view
                    .findViewById(R.id.nombreProduct);
            final TextView price = (TextView) view
                    .findViewById(R.id.precio_producto);
            // TODO SRN Comemtado hasta implementación final ImageView imageEdit
            // = (ImageView) view
            // .findViewById(R.id.imageEdit);
            CheckBox checkbox = (CheckBox) view.findViewById(R.id.checkProduct);
            checkbox.setChecked(false);
            // cacheamos las vistas
            productosHolder.name = name;
            productosHolder.price = price;
            // TODO SRN comentado hasta implementación productosHolder.image =
            // imageEdit;
            productosHolder.checkbox = checkbox;

            //se ejecuta al pulsar el checkbox
            productosHolder.checkbox
                    .setOnCheckedChangeListener(checkedChangeListener);

            //Edición de la lista de la compra
            dialogEdit = new DialogEditListaCompraRow();
            manager = ((ProductSelectionActivity) context).getFragmentManager();


            // lincamos las vistas al view
            view.setTag(productosHolder);


        } else {
            productosHolder = (ProductViewHolder) view.getTag();
        }

        if (productos != null) {
            productosHolder.name.setText(prod.getNombreProducto());
            productosHolder.price.setText(Utils.textToEuros((prod.getPrecio())));

            //esto se realiza asi para evitar errores en los check de las lista
            Productos producto = prod;
            productosHolder.checkbox.setTag(producto);
            productosHolder.checkbox.setChecked(producto.isSelected());

            //indicamos que el producto se ha seleccionado
            prod.setSelected(producto.isSelected());
        }

        //se ejecuta al pulsar prolongadamente, es necesario que esté aquí para obetener
        //correctamente los datos del producto
        view.setOnLongClickListener(new OnLongClickListener() {

            @Override
            public boolean onLongClick(View v) {

                int idProducto = prod.getId();
                BigDecimal cantidad = prod.getPrecio();
                String nombre = prod.getNombreProducto();

                Bundle args = new Bundle();
                args.putString(Productos.NOMBRE_PRODUCTO, nombre);
                args.putDouble(Productos.PRECIO_PRODUCTO, cantidad.doubleValue());
                args.putInt(Productos.ID_PRODUCTO, idProducto);
                dialogEdit.setArguments(args);
                dialogEdit.show(manager, "DialogEditListaCompraRow");

                return false;
            }
        });

        return view;
    }

    @Override
    public int getCount() {
        // el tamaño
        return productos.size();
    }

    @Override
    public Productos getItem(int arg0) {
        // obtenemos el producto
        return productos.get(arg0);
    }

    @Override
    public long getItemId(int arg0) {
        // TODO Auto-generated method stub
        return 0;
    }

    /**
     * Esto permite realizar el filtrado de los valores de la lista
     */
    @Override
    public Filter getFilter() {
        return new Filter() {

            @Override
            protected FilterResults performFiltering(CharSequence constraint) {

                //metodo auxiliar de filtrado
                ArrayList<Productos> filteredResults = new ArrayList<Productos>();

                //comprobamos que esten en el backup de productos
                for (Productos pro : productosBackUp) {
                    if (pro.getNombreProducto().toLowerCase().contains(constraint.toString())) {
                        //añadimos a los resultados filtrados
                        filteredResults.add(pro);

                    }
                }

                //devolvemos los valores filtrados
                FilterResults results = new FilterResults();
                results.values = filteredResults;

                return results;
            }

            //publicamos los resultados
            @Override
            protected void publishResults(CharSequence constraint,
                                          FilterResults results) {
                productos = (ArrayList<Productos>) results.values;
                ListaProductosAdapter.this.notifyDataSetChanged();

            }
        };
    }

    /**
     * Contenedor de datos de la vista
     *
     * @author salrio
     */
    private static class ProductViewHolder {
        protected TextView name;
        protected TextView price;
        protected ImageView image;
        // protected TextView amount;
        protected CheckBox checkbox;
    }
}
