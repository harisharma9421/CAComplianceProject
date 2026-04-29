#!/usr/bin/env bash
set -euo pipefail
API=http://localhost:8080/api
jq_py() { python -c "import sys,json; d=json.load(sys.stdin); $1"; }

echo "=== 1. Super admin login ==="
SA=$(curl -sS -X POST $API/auth/login -H "Content-Type: application/json" \
  -d '{"email":"superadmin@smartca.com","password":"SuperAdmin@123"}' \
  | jq_py "print(d['data']['accessToken'])")
echo "SA token ok"

echo ""
echo "=== 2. Ensure a seeded service exists ==="
SVCS=$(curl -sS $API/public/services)
echo "$SVCS" | head -c 400; echo
SVC_ID=$(echo "$SVCS" | jq_py "arr=d.get('data') or []; hit=[s for s in arr if s.get('code')=='GST_FILING']; print(hit[0]['id'] if hit else (arr[0]['id'] if arr else ''))")
if [ -z "$SVC_ID" ]; then
  echo "--- Creating GST_FILING service ---"
  SVC=$(curl -sS -X POST $API/super-admin/services \
    -H "Authorization: Bearer $SA" -H "Content-Type: application/json" \
    -d '{"code":"GST_FILING","name":"GST Filing","description":"Goods and Services Tax return filing","category":"TAXATION"}')
  echo "$SVC" | head -c 300; echo
  SVC_ID=$(echo "$SVC" | jq_py "print(d['data']['id'])")
fi
echo "Using service: $SVC_ID"

echo ""
echo "=== 3. Seed two document templates for the service ==="
for row in \
  "PAN_CARD|PAN Card|Permanent Account Number|.txt,application/pdf,image/*|true|0" \
  "GST_CERT|GSTIN Certificate|GST registration certificate|.txt,application/pdf,image/*|true|1" \
  "INVOICE|Invoice|Any sales invoice|.txt,application/pdf,image/*|false|2"
do
  IFS='|' read -r code label desc allowed required order <<< "$row"
  R=$(curl -sS -X POST "$API/services/$SVC_ID/documents" \
    -H "Authorization: Bearer $SA" -H "Content-Type: application/json" \
    -d "{\"code\":\"$code\",\"label\":\"$label\",\"description\":\"$desc\",\"allowedTypes\":\"$allowed\",\"required\":$required,\"displayOrder\":$order}")
  echo "  $code: $(echo "$R" | head -c 180)"
done

echo ""
echo "=== 4. List templates for service ==="
curl -sS "$API/services/$SVC_ID/documents" -H "Authorization: Bearer $SA" | head -c 600; echo

echo ""
echo "=== 5. Find an approved firm ==="
TENANT_ID=$(curl -sS $API/public/firms | jq_py "print(d['data'][0]['id'])")
echo "Tenant: $TENANT_ID"

echo ""
echo "=== 6. Client login (reuse chris@client.test, register if missing) ==="
CT_RAW=$(curl -sS -X POST $API/auth/login -H "Content-Type: application/json" \
  -d '{"email":"chris@client.test","password":"ChrisC@1"}')
CT=$(echo "$CT_RAW" | jq_py "print(d.get('data',{}).get('accessToken','') if isinstance(d.get('data',{}),dict) else '')")
if [ -z "$CT" ]; then
  echo "Registering client..."
  curl -sS -X POST $API/client/register -H "Content-Type: application/json" \
    -d "{\"fullName\":\"Chris Client\",\"email\":\"chris@client.test\",\"password\":\"ChrisC@1\",\"firmIds\":[\"$TENANT_ID\"]}" > /dev/null
  CT=$(curl -sS -X POST $API/auth/login -H "Content-Type: application/json" \
    -d '{"email":"chris@client.test","password":"ChrisC@1"}' \
    | jq_py "print(d['data']['accessToken'])")
fi
echo "Client token ok"

echo ""
echo "=== 7. Create request ==="
REQ_RAW=$(curl -sS -X POST $API/requests -H "Authorization: Bearer $CT" -H "Content-Type: application/json" \
  -d "{\"tenantId\":\"$TENANT_ID\",\"serviceId\":\"$SVC_ID\"}")
echo "$REQ_RAW" | head -c 500; echo
REQ_ID=$(echo "$REQ_RAW" | jq_py "print(d.get('data',{}).get('id','') if isinstance(d.get('data',{}),dict) else '')")
if [ -z "$REQ_ID" ]; then
  echo "ERROR: couldn't create request"
  exit 1
fi
echo "Request: $REQ_ID"

echo ""
echo "=== 8. Checklist ==="
CL=$(curl -sS "$API/requests/$REQ_ID/checklist" -H "Authorization: Bearer $CT")
echo "$CL" | head -c 800; echo
T_PAN=$(echo "$CL" | jq_py "print([i for i in d['data'] if i['code']=='PAN_CARD'][0]['templateId'])")
T_GST=$(echo "$CL" | jq_py "print([i for i in d['data'] if i['code']=='GST_CERT'][0]['templateId'])")
echo "PAN template: $T_PAN"
echo "GST template: $T_GST"

echo ""
echo "=== 9. Submit too early — expect 422 ==="
curl -sS -o out-early.json -w "HTTP %{http_code}\n" \
  -X POST "$API/requests/$REQ_ID/submit" -H "Authorization: Bearer $CT"
cat out-early.json 2>/dev/null; echo

echo ""
echo "=== 10. Build sample files with real PAN/GST content ==="
cat > pan-sample.txt <<TXT
Government of India
Income Tax Department

Name: Chris Client
PAN: ABCDE1234F
Date of Birth: 01-01-1990

Sample PAN card for OCR testing.
TXT

cat > gst-sample.txt <<TXT
GST Registration Certificate
GSTIN: 22ABCDE1234F1Z5
Legal Name: Chris Client
Trade Name: Chris Enterprises

Invoice Value: Rs. 25000.00
Total: 25,000.00
TXT

echo ""
echo "=== 11. Upload PAN ==="
U1=$(curl -sS -X POST "$API/requests/$REQ_ID/upload?templateId=$T_PAN" \
  -H "Authorization: Bearer $CT" -F "file=@pan-sample.txt;type=text/plain")
echo "$U1" | head -c 500; echo
DOC_PAN=$(echo "$U1" | jq_py "print(d['data']['documentId'])")
echo "Doc (PAN): $DOC_PAN"

echo ""
echo "=== 12. Upload GST ==="
U2=$(curl -sS -X POST "$API/requests/$REQ_ID/upload?templateId=$T_GST" \
  -H "Authorization: Bearer $CT" -F "file=@gst-sample.txt;type=text/plain")
echo "$U2" | head -c 500; echo
DOC_GST=$(echo "$U2" | jq_py "print(d['data']['documentId'])")

echo ""
echo "=== 13. Disallowed type test — expect 422 ==="
echo "fake exe content" > bad.exe
curl -sS -o out-bad.json -w "HTTP %{http_code}\n" \
  -X POST "$API/requests/$REQ_ID/upload?templateId=$T_PAN" \
  -H "Authorization: Bearer $CT" -F "file=@bad.exe;type=application/octet-stream"
cat out-bad.json 2>/dev/null; echo

echo ""
echo "=== 14. Poll OCR for PAN ==="
for i in 1 2 3 4 5 6 7 8 9 10; do
  S=$(curl -sS "$API/documents/$DOC_PAN/ocr-status" -H "Authorization: Bearer $CT")
  ST=$(echo "$S" | jq_py "print(d['data']['status'])")
  P=$(echo "$S" | jq_py "print(d['data'].get('progress','-'))")
  echo "  poll $i: status=$ST progress=$P"
  if [ "$ST" = "COMPLETED" ] || [ "$ST" = "FAILED" ]; then break; fi
  sleep 0.5
done

echo ""
echo "=== 15. Extracted data for PAN ==="
curl -sS "$API/documents/$DOC_PAN/extracted-data" -H "Authorization: Bearer $CT"; echo

echo ""
echo "=== 16. Extracted data for GST ==="
for i in 1 2 3 4 5; do
  S=$(curl -sS "$API/documents/$DOC_GST/ocr-status" -H "Authorization: Bearer $CT")
  ST=$(echo "$S" | jq_py "print(d['data']['status'])")
  [ "$ST" = "COMPLETED" ] && break
  sleep 0.4
done
curl -sS "$API/documents/$DOC_GST/extracted-data" -H "Authorization: Bearer $CT"; echo

echo ""
echo "=== 17. Submit request (all required done) ==="
curl -sS -X POST "$API/requests/$REQ_ID/submit" -H "Authorization: Bearer $CT" | head -c 600; echo

echo ""
echo "=== 18. Super admin verifies PAN ==="
curl -sS -X POST "$API/documents/$DOC_PAN/verify" \
  -H "Authorization: Bearer $SA" -H "Content-Type: application/json" \
  -d '{"name":"Chris Client","pan":"ABCDE1234F","gstin":"22ABCDE1234F1Z5","amount":25000,"notes":"Verified"}' \
  | head -c 500; echo

echo ""
echo "=== 19. Filing status poll ==="
for i in 1 2 3 4 5 6 7; do
  S=$(curl -sS "$API/documents/$DOC_PAN/filing-status" -H "Authorization: Bearer $SA")
  ST=$(echo "$S" | jq_py "print(d['data']['status'])")
  echo "  poll $i: $ST"
  if [ "$ST" = "FILED" ] || [ "$ST" = "FAILED" ]; then
    echo "  final: $S"
    break
  fi
  sleep 0.9
done

echo ""
echo "=== 20. Chat endpoint ==="
curl -sS -X POST "$API/chat" -H "Authorization: Bearer $CT" -H "Content-Type: application/json" \
  -d '{"message":"In one sentence, what is a PAN card?"}'
echo ""

echo ""
echo "=== DONE ==="
