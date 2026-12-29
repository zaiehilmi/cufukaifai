package com.zaie.cufukaifai.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri

object PanduanOnboarding {

    // Tukar ke URL *.gitbook.io apabila GitBook Space diterbitkan.
    const val PANDUAN_URL =
        "https://github.com/zaiehilmi/cufukaifai/blob/main/docs/panduan/README.md"

    val SQL_GATEWAY_SCRIPT: String = """
        -- Gateway RPC (Mesti dijalankan sekali secara manual di Supabase SQL Editor)
        create or replace function jalankan_migrasi(p_version int, p_sql text)
        returns void as $$
        begin
            create extension if not exists "uuid-ossp";

            create table if not exists app_migrations (
                version int primary key,
                applied_at timestamptz default now()
            );

            alter table app_migrations enable row level security;

            if not exists (select 1 from app_migrations where version = p_version) then
                execute p_sql;
                insert into app_migrations (version) values (p_version);
            end if;
        end;
        $$ language plpgsql security definer;
    """.trimIndent()

    fun bukaPautanLuaran(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            // Tiada pelayar tersedia untuk membuka pautan
        }
    }

    fun salinKePapanKeratan(context: Context, label: String, teks: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(label, teks))
    }
}
