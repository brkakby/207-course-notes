# Yazili Exercise Cevaplari

Ders notlarindaki, otomatik testi olmayan tasarim sorularinin cevaplari.
Bunlar MarkUs'a teslim edilmiyor; kendi calisma notlarim.

Diyagramli cevaplar ayri dosyalarda:

- Bolum 3, Soru 2 -> [vehicles-uml-starter.puml](../plantuml/exercises/vehicles-uml-starter.puml)
- Bolum 8, Soru 1 -> [library-uml-starter.puml](../plantuml/exercises/library-uml-starter.puml)

Bolum 3, Soru 1'in (UML'den Java'ya) cevabi ders notlarinin icinde katlanmis
halde zaten veriliyor.

---

## Bolum 8, Soru 2 - Senaryo yuruyusu

**Senaryo:** Bir uye, su an odunctte olan bir ogeye hold koyar.

| # | Adim | Sorumlu sinif | Isbirligi |
|---|------|---------------|-----------|
| 1 | Uyeyi tani (uye numarasiyla giris yapmis) | `Member` | - |
| 2 | Ogeyi katalog numarasindan bul | `Catalogue` | `Item` |
| 3 | Bu oge odunc alinabilir mi? | cagiran kod | `Borrowable` |
| 4 | Oge su an odunctte mi? | `Loan` | `Borrowable` |
| 5 | Hold nesnesini yarat | `Member` | `Hold`, `Borrowable` |
| 6 | Hold'u hatirla | `Borrowable` | `Hold` |
| 7 | Uyeye onay goster | cagiran kod | `Hold` |

### Yuruyus sirasinda ortaya cikan eksikler

Her tikandigim yerde diyagrama bir sorumluluk eklemem gerekti; exercise'in
istedigi sey tam olarak bu.

- **Adim 3.** `Catalogue.findByCatalogueNumber` bir `Item` donduruyor, ama hold
  sadece `Borrowable` ogelere konulabilir. Yani cagiran kodun elindeki `Item`'in
  gercekten `Borrowable` olup olmadigini sinamasi gerekiyor. Bu, arayuz
  tasariminin faturasi: tip guvenligini kazandik ama bir yerde tip kontrolu
  yapmak zorundayiz. Alternatif, `Catalogue`'a `findBorrowable(...)` diye ikinci
  bir arama metodu eklemek olurdu.
- **Adim 4.** `Borrowable.isOnLoan()` diye bir metot koydum ama ogenin kendisi
  bunu bilmiyor; bilgi `Loan` nesnesinde. Demek ki bir ogeden onun aktif
  `Loan`'ina ulasmanin bir yolu olmali. Diyagrama
  `Loan "0..1" --> "1" Borrowable` iliskisini bu yuzden ekledim.
- **Adim 6.** Hold'u yaratmak yetmiyor, biri onu saklamali. Cunku hold'un
  okunacagi an, oge iade edildigi an - ve o anda elimizde olan nesne ogenin
  kendisi. En kolay bulunan yer orasi oldugu icin hold'lari ogeye bagladim.
  Uyeye baglasaydik, iade aninda "bu ogeyi kim bekliyor?" sorusunu cevaplamak
  icin butun uyeleri taramak gerekirdi.
- **Senaryoyu tekrar yurutunce cikan yeni is:** oge iade edildiginde siradaki
  hold sahibine haber verilmeli. Bu spesifikasyonda yazmiyor ama senaryonun
  mantiksal devami - gercek bir projede burada musteriye soru sorardin.

### "Bir ogenin odunctte oldugunu hangi sinif bilmeli?"

**Aday 1 - `Item`/`Borrowable` kendisi** (bir `currentLoan` referansi veya
`onLoan` bayragi). Elinde zaten oge varken cevabi tek adimda alirsin, arama yok.
Bedeli: ayni bilgi iki yerde durur (hem ogede hem `Loan`'da) ve ikisi tutarsiz
kalabilir - klasik senkronizasyon hatasi kaynagi. Ayrica katalog kaydi olan bir
nesne, dolasim (circulation) durumunu da tasimaya baslar; iki ayri sorumluluk
tek sinifta birlesir, yani SRP ihlaline dogru kayar.

**Aday 2 - `Loan` / bir `LoanRegistry`** (kutuphanenin odunc kayitlari). Tek
dogruluk kaynagi: odunctte olmak zaten "aktif bir `Loan` var" demek, ayri bir
bayrak tutmazsin. Ustelik gecmis, son teslim tarihi, kimde oldugu gibi sorularin
hepsi ayni yerden cevaplanir. Bedeli: soruyu sormak icin kayit defterine
erisimin olmasi ve onu araman gerekiyor - yani bu bilgiye ihtiyac duyan her yer
bir referans tasimak zorunda.

**Ucuncu bir aday `Member`**, yani "uyenin odunc aldiklari listesi". Bunu
elerdim: "su oge odunctte mi?" sorusu icin butun uyeleri taramak gerekir, soru
ile veri yapisi birbirine ters.

**Tercihim Aday 2**, tek dogruluk kaynagi oldugu icin. Performans gercekten
sorun olursa `Item` uzerinde bir `currentLoan` referansini onbellek olarak
tutabilirsin - ama o alani yalnizca kayit defterinin degistirmesi sartiyla,
yoksa iki kaynak ayrisir.

---

## Bolum 8, Soru 3 - User story'den use case'e

**Adi:** Calisma odasi rezerve et

**Birincil aktor:** Ogrenci

**On kosullar** (olgu olarak, gizli adim olarak degil):

- Ogrenci sisteme giris yapmis durumda.
- Ogrenci bir oda, tarih ve saat secmis durumda.
- Odalar ve takvimleri sistemde tanimli.

**Tetikleyici:** Ogrenci rezervasyon talebini gonderir.

**Basari sonucu:** Secilen oda, tarih ve saat icin ogrenciye ait bir rezervasyon
kaydedilmistir; ayni oda ve saatte baska rezervasyon yoktur; ogrenci bir onay
gorur.

**Ana basari senaryosu:**

1. Ogrenci, sectigi oda/tarih/saat icin rezervasyon talebini gonderir.
2. Sistem ogrencinin oturumunun gecerli ve rezervasyon yapmaya yetkili oldugunu
   dogrular.
3. Sistem, o odada istenen saatle cakisan bir rezervasyon olmadigini denetler.
4. Sistem rezervasyonu ogrenci adina kaydeder.
5. Sistem oda, tarih ve saati iceren onayi gosterir.

**Uzanti - 3a. Oda artik musait degil** (ogrenci sectikten sonra, talebi
gondermeden once baskasi almis):

- 3a1. Sistem rezervasyon olusturmaz.
- 3a2. Sistem odanin alindigini bildirir ve alternatif saatleri/odalari gosterir.
- 3a3. Ogrenci baska bir slot secerse senaryo 1. adimdan yeniden baslar.
- Sistemin durumu degismez. Ogrencinin gordugu: "bu saat dolu" uyarisi ve
  alternatifler.

**Ikinci makul uzanti - 2a. Ogrencinin oturumu sona ermis:**

- 2a1. Sistem rezervasyon olusturmaz.
- 2a2. Sistem ogrenciden tekrar giris yapmasini ister.
- 2a3. Giris basariliysa senaryo 1. adimdan devam eder.
- Durum degismez, cunku hicbir kayit yazilmadi.

(Bir ucuncusu de mumkun: *4a - ogrencinin ayni saatte baska bir odada
rezervasyonu var.* Bu da reddedilir ve durum degismez. Spesifikasyonda yazmiyor,
varsayim oldugunu belirterek eklerdim.)

### Gozden gecirme sorularina gore kontrol

- **Tek bir kullanici hedefi mi?** Evet - "bir odayi rezerve et".
  "Rezervasyonlarimi yonet" bir epic olurdu, "rezervasyon formunu yap" ise
  implementasyon gorevi.
- **On kosullar olgu olarak mi yazilmis?** Evet. "Ogrenci giris yapar" bir adim
  degil, "giris yapmis durumdadir" bir olgu. Aksi halde her use case oturum acma
  adimlarini tekrar ederdi.
- **Her adim bir aktor eylemi veya gozlemlenebilir sistem sorumlulugu mu?** Evet;
  "sistem denetler", "sistem kaydeder", "sistem gosterir".
- **Hata yollari basari yolundan ayri mi?** Evet, uzantilar ayri ve her biri ana
  senaryodaki belirli bir adima (3, 2) bagli.
- **Basari sonucu test edilebilir mi?** Evet - rezervasyonun varligi ve
  cakismanin yoklugu dogrudan kontrol edilebilir iddialar.
- **UI/sinif/veritabani detayina erken girilmis mi?** Hayir. "Buton", "tablo",
  "SQL" gecmiyor; 3. adim cakisma olmadigini soyluyor ama bunun nasil saklandigini
  soylemiyor.

### Dikkat ceken tasarim noktasi

3a uzantisinin varligi, musaitlik kontrolunun (3. adim) kayit islemiyle (4. adim)
bolunmez bicimde yapilmasi gerektigini ima ediyor. Ikisinin arasinda bir bosluk
varsa iki ogrenci ayni odayi ayni anda kapabilir. Spesifikasyondaki "bir odanin
ayni anda iki rezervasyonu olamaz" kurali, yani, bir eszamanlilik gereksinimi -
use case bunu nasil cozecegini soylemez ama varligini gorunur kilar.
