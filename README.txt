FakeBoard (Fabric 1.21.4, tylko klient)

Budowanie:  gradle build   (Java 21)  -> build/libs/fakeboard-1.0.0.jar
Wrzuc jar do .minecraft/mods razem z Fabric API.

Pola (wartosc to dowolny tekst: spacje, przecinki, kropki, $ ...):
  /fb nick Br1_ng_dead_
  /fb klan ZACO
  /fb serca 20
  /fb czas 120d 3h
  /fb kasa 1,5mld$
  /fb kille 30
  /fb smierci 0
  /fb <pole>          (bez wartosci = przywraca prawdziwa wartosc tego pola)
  /fb reset           (przywraca wszystko)

Profile graczy (zapis w config/fakeboard.json):
  /fb zapisz Nick     zapisuje aktualne ustawienia jako profil "Nick"
  /fb gracz Nick      laduje profil (jak nie ma - tylko podmienia nick)
  /fb lista
  /fb usunprofil Nick

Ukrywanie graczy (przelaczniki, wpisz ponownie zeby wylaczyc):
  /fb ukryj       nie renderuje innych graczy (model, nick, cien)
  /fb przenikaj   gracze nie maja hitboxa dla celownika (klikasz przez nich)
