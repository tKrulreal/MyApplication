package com.example.vocab;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import java.io.Serializable;
import java.util.ArrayList;

public class MyAdapter extends RecyclerView.Adapter<MyAdapter.ViewHolder> {

   private Context context;
   private ArrayList<Vocab> data;

   // Constructor để khởi tạo Adapter với dữ liệu và Context
   public MyAdapter(Context context, ArrayList<Vocab> data) {
       this.context = context;
       this.data = data;
   }

   // Tạo ViewHolder cho mỗi mục trong danh sách
   @NonNull
   @Override
   public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
       View view = LayoutInflater.from(context).inflate(R.layout.item_list, parent, false);
       return new ViewHolder(view);
   }

   @Override
   public void onBindViewHolder(@NonNull MyAdapter.ViewHolder holder, int position) {
       String item = data.get(position).term;
       holder.textView.setText(item);

   }

   // Trả về số lượng mục trong danh sách
   @Override
   public int getItemCount() {
       return data.size();
   }

   public class ViewHolder extends RecyclerView.ViewHolder {
       TextView textView;
//
//       public ViewHolder(@NonNull View itemView) {
//           super(itemView);
//           textView = itemView.findViewById(R.id.text_view);
//           textView.setOnClickListener(new View.OnClickListener() {
//               @Override
//               public void onClick(View v) {
//
//                   int position = getBindingAdapterPosition();
//                   if (position != RecyclerView.NO_POSITION) {
////                       //Fragment
////                       VocabFragment vocabFragment = new VocabFragment(data.get(position));
////
////                       FragmentManager fragmentManager =
////                               ((MainActivity) context).getSupportFragmentManager();
////
////                       FragmentTransaction fragmentTransaction =
////                               fragmentManager.beginTransaction();
////
////                       fragmentTransaction.replace(R.id.fragment_container, vocabFragment);
////                       fragmentTransaction.addToBackStack(null);
////                       fragmentTransaction.commit();
////                       //DialogFragment
////                       VocabFragment dialogFragment = new VocabFragment(data.get(position));
////                       dialogFragment.show(((MainActivity) context).getSupportFragmentManager(), "detail_dialog");
//////                       //vocabdetaolActivity
////                       Intent intent = new Intent(context, VocabDetailActivity.class);
////                       intent.putExtra("vocab", data.get(position));
////                       context.startActivity(intent);
//                       //pager
//                       Intent intent = new Intent(context, VocabDetailActivity.class);
//                       intent.putExtra("vocabList", data);
//                       intent.putExtra("position", position);
//                       context.startActivity(intent);
//                   }
//               }
//           });
//       }
////alertdialog
//       public ViewHolder(@NonNull View itemView) {
//           super(itemView);
//           textView = itemView.findViewById(R.id.text_view);
//           textView.setOnClickListener(v -> {
//               int position = getAdapterPosition();
//               if (position != RecyclerView.NO_POSITION) {
////                   AlertDialog.Builder builder = new AlertDialog.Builder(context);
////                   builder.setTitle(data.get(position).term);
////                   builder.setMessage(data.get(position).def + "\n" + data.get(position).ipa);
////                   builder.setCancelable(false);
////                   builder.setPositiveButton("Đóng", (dialog, which) -> dialog.dismiss());
////                   AlertDialog alertDialog = builder.create();
////                   alertDialog.show();
//                   //Tạo một AlertDialog với layout tùy chỉnh
//                   AlertDialog.Builder builder = new AlertDialog.Builder(context);
//                   LayoutInflater inflater = LayoutInflater.from(context);
//                   View dialogView = inflater.inflate(R.layout.vocab_layout, null);
//                   TextView defTextView = dialogView.findViewById(R.id.defTextView);
//                   TextView ipaTextView = dialogView.findViewById(R.id.ipaTextView);
//                   defTextView.setText(data.get(position).def);
//                   ipaTextView.setText(data.get(position).ipa);
//                   builder.setView(dialogView);
//                   builder.setCancelable(false);
//                   builder.setPositiveButton("Đóng", (dialog, which) -> dialog.dismiss());
//                   builder.setTitle(data.get(position).term);
//                   AlertDialog alertDialog = builder.create();
//                   alertDialog.show();
//               }
//           });
//       }
//   }
//}
//xoay ngang
public ViewHolder(@NonNull View itemView) {
    super(itemView);
    textView = itemView.findViewById(R.id.text_view);
    textView.setOnClickListener(v -> {
        int position = getAdapterPosition();
        if (position != RecyclerView.NO_POSITION) {
            if(context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT){
                Intent intent = new Intent(context, VocabDetailActivity.class);
                intent.putExtra("vocabList", data);
                intent.putExtra("position", position);
                context.startActivity(intent);
            }else{
                VocabFragment vocabFragment = new VocabFragment(data.get(position));
                FragmentManager fragmentManager = ((MainActivity) context).getSupportFragmentManager();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.replace(R.id.fragment_container, vocabFragment);
                fragmentTransaction.commit();

            }

        }
    });
}
//Khi nhấn vào nghĩa của từ(frame_container), hiển thị một dialog có nội dung: "Bạn đang xem nghĩa của từ <từ tiếng Anh"

   }
}
//class Vocab {
//   String term;
//   String def;
//   String ipa;
//
//   public Vocab(String term, String def, String ipa) {
//       this.term = term;
//       this.def = def;
//       this.ipa = ipa;
//   }
//}
//gọi sang trang mới hình 4
class Vocab implements Serializable {
    String term;
    String def;
    String ipa;

    public Vocab(String term, String def, String ipa) {
        this.term = term;
        this.def = def;
        this.ipa = ipa;
    }
}