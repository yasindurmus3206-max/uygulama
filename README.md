# EzberKolay (Android MVP)

Arapça-Türkçe **ayet** ve **Tac hadis** ezberini kolaylaştırmak için sade bir Android uygulaması.

## Özellikler
- Ayet ayet ezber ekranı (gizle/göster + "Ezberledim")
- Hadis metin metin ezber ekranı (gizle/göster + "Ezberledim")
- Günlük hedef belirleme
- Günlük ilerleme takibi
- Her gün otomatik hatırlatma bildirimi (varsayılan 20:00)

## Veri dosyaları
Bu depoda örnek veri ile gelir:
- `app/src/main/assets/quran_verses_tr_ar_sample.json`
- `app/src/main/assets/tac_hadith_sample.json`

Üretimde, tüm Kur'an ayetleri ve Tac kitabı hadisleri aynı şema ile bu dosyalara yerleştirilebilir.

## Çalıştırma
1. Android Studio ile projeyi açın.
2. Gerekirse Gradle Sync yapın.
3. `app` modülünü bir emülatör veya fiziksel cihazda çalıştırın.

## Not
- Android 13+ cihazlarda bildirim izni kullanıcıdan istenmelidir.
- Bu sürüm MVP'dir; ileri aşamada arama, filtreleme, seviye bazlı tekrar ve bulut yedekleme eklenebilir.
