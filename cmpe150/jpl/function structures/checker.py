import os

# --- AYARLAR ---
# Bu klasör isimlerinin senin bilgisayarındakilerle AYNI olduğundan emin ol.
MY_OUTPUTS = "outputs"  # Senin kodunun ürettiği outputlar
MY_ERRORS = "errors"  # Senin kodunun ürettiği errorlar
REF_OUTPUTS = "outputs_corrects"  # Hocanın verdiği doğru output klasörü
REF_ERRORS = "errors_corrects"  # Hocanın verdiği doğru error klasörü
TEST_COUNT = 159  # Test sayısı (exec.py ile aynı olmalı)


def read_file(path):
    """
    Dosyayı okur ve içeriğini temizler (strip).
    Dosya yoksa None döner.
    """
    if not os.path.exists(path):
        return None
    try:
        with open(path, "r", encoding="utf-8") as f:
            content = f.read().strip()
            # Bazen dosya var ama içi boş olabilir, bunu da boş string sayalım
            return content if content else ""
    except Exception:
        return None


def check_test_cases():
    print(f"{'TEST ID':<10} | {'OUTPUT DURUMU':<20} | {'ERROR DURUMU':<20}")
    print("-" * 60)

    passed_count = 0
    total_checked = 0

    for i in range(TEST_COUNT):
        test_name = f"Test {i}"

        # --- DOSYA YOLLARI ---
        my_out_path = os.path.join(MY_OUTPUTS, f"output-{i}.txt")
        ref_out_path = os.path.join(REF_OUTPUTS, f"output-{i}.txt")

        my_err_path = os.path.join(MY_ERRORS, f"err-{i}.txt")
        ref_err_path = os.path.join(REF_ERRORS, f"err-{i}.txt")

        # --- İÇERİKLERİ OKU ---
        my_out = read_file(my_out_path)
        ref_out = read_file(ref_out_path)
        my_err = read_file(my_err_path)
        ref_err = read_file(ref_err_path)

        # --- 1. OUTPUT KARŞILAŞTIRMA ---
        out_status = "✅ PASS"

        if ref_out is None:
            # Hoca bu test için output dosyası vermemişse (belki sadece error testidir)
            if my_out is not None and my_out != "":
                out_status = "❓ REF YOK (SENDE VAR)"
            else:
                out_status = "Skipped (Ref Yok)"
        else:
            # Hocada output var, karşılaştıralım
            if my_out != ref_out:
                if my_out is None:
                    out_status = "❌ FAIL (DOSYA YOK)"
                else:
                    out_status = "❌ FAIL (FARKLI)"

        # --- 2. ERROR KARŞILAŞTIRMA ---
        err_status = "✅ PASS"

        # Mantık: Hocada error varsa sende de AYNI error olmalı.
        # Hocada error yoksa sende de error OLMAMALI (None olmalı).

        if ref_err is None:
            # Hoca hata beklemiyor
            if my_err is not None:
                err_status = "❌ FAIL (HATASIZ OLMALI)"
        else:
            # Hoca hata bekliyor
            if my_err != ref_err:
                if my_err is None:
                    err_status = "❌ FAIL (HATA YAKALANMADI)"
                else:
                    err_status = "❌ FAIL (YANLIŞ HATA)"

        # --- SONUÇ YAZDIRMA ---
        # Eğer output "Skipped" ise puanlamaya katmayalım veya output yoksa error'a bakalım.

        is_pass = True

        # Output kontrolü (Ref varsa mutlaka tutmalı)
        if ref_out is not None and my_out != ref_out:
            is_pass = False

        # Error kontrolü (Ref varsa tutmalı, Ref yoksa my_err None olmalı)
        if ref_err is not None and my_err != ref_err:
            is_pass = False
        if ref_err is None and my_err is not None:
            is_pass = False

        if is_pass:
            passed_count += 1
        else:
            # Sadece hatalıları yazdır (konsol kalabalık olmasın diye)
            # İstersen bu 'else'yi kaldırıp hepsini yazdırabilirsin.
            print(f"{test_name:<10} | {out_status:<20} | {err_status:<20}")

    print("-" * 60)
    print(f"SONUÇ: {passed_count} / {TEST_COUNT} test başarıyla geçti.")


if __name__ == "__main__":
    # Klasörlerin varlığını kontrol et
    if not os.path.exists(MY_OUTPUTS) or not os.path.exists(MY_ERRORS):
        print("UYARI: 'outputs' veya 'errors' klasörü bulunamadı.")
        print("Lütfen önce exec.py (test runner) kodunu çalıştırın.")
    else:
        check_test_cases()