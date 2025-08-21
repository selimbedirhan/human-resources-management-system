# Backend API Sözleşmesi 

## Çalışanlar
- `GET /api/employees?page=&size=&sort=&q=`
- `GET /api/employees/{id}`
- `POST /api/employees` (HR/ADMIN)
- `PUT /api/employees/{id}` (HR/ADMIN)
- `DELETE /api/employees/{id}` (HR/ADMIN)

**Arama (`q`)**
- Ad/soyad/email/pozisyon alanlarına `ILIKE`/`contains` arama.

## İzinler
- `GET /api/leaves?page=&size=&sort=&employeeId=&status=&year=`
- `GET /api/leaves/{id}`
- `POST /api/leaves` — Yeni izin talebi
  - Body: `{ employeeId, startDate, endDate, type, note }`
  - Sunucu, iş günü hesaplayıp (hafta sonu hariç) `daysUsed` alanını set eder.
  - Yıllık toplam 20 günü aşarsa `400 BAD_REQUEST` (`LEAVE_LIMIT_EXCEEDED`).
- `PUT /api/leaves/{id}/cancel` — Başlamadıysa tam iade, başladıysa `status=PARTIAL` ve güncellenmiş `endDate` ile kısmi iade.
- `PUT /api/leaves/{id}` — Kısmi gün/güncelleme (yalnızca `endDate` ileri/geri ayarı ve `note`).
- `GET /api/leaves/summary?employeeId=&year=` — `{ year, allowance:20, used, remaining, history:[...] }`
- Leave Status: `PENDING`, `APPROVED`, `REJECTED`, `CANCELLED`, `PARTIAL`, `STARTED`, `COMPLETED`


## Dokümanlar (Çalışana bağlı)
- `GET /api/employees/{id}/documents`
- `POST /api/employees/{id}/documents` (multipart) — Field adı: `file`
  - Kabul edilen türler: pdf, docx, jpg, jpeg, png
  - Maks boyut: 10MB
- `DELETE /api/employees/{id}/documents/{docId}`
- `GET /api/document/{docId}/download` — Dosyayı indir (yetkili ise)


### Leave Kuralları
- Yıllık izin hakkı: 20 gün.
- Hafta sonu + resmi tatiller düşülmez.
- **İptal**: `now < startDate` -> tüm günler iade, `status=CANCELLED`.
- **Kısmi**: `startDate <= now <= endDate` -> `endDate=now-1`, kalan gün iade, `status=PARTIAL`.
- **Başlamış**: `now > endDate` -> `status=COMPLETED`.