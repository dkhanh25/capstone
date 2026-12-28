"""Review the catalog drafts as a signed-in operator, then publish the ones you approve.

Every approval is recorded under the account that signs in, so the real reviewer must run this.
"""
import argparse
import getpass
import json
import pathlib
import sys
import urllib.error
import urllib.request
import uuid

HERE = pathlib.Path(__file__).parent


class Api:
    def __init__(self, base):
        self.base, self.token = base.rstrip("/") + "/api/v1", None

    def call(self, method, path, body=None, etag=None):
        headers = {"Content-Type": "application/json", "User-Agent": "eterate-catalog",
                   "Idempotency-Key": str(uuid.uuid4())}
        if self.token:
            headers["Authorization"] = f"Bearer {self.token}"
        if etag:
            headers["If-Match"] = etag
        data = None if body is None else json.dumps(body).encode()
        request = urllib.request.Request(self.base + path, data=data, method=method, headers=headers)
        try:
            with urllib.request.urlopen(request, timeout=30) as response:
                text = response.read()
                return json.loads(text) if text else None, response.headers.get("ETag")
        except urllib.error.HTTPError as failure:
            problem = json.loads(failure.read() or b"{}")
            sys.exit(f"{method} {path}: {failure.code} {problem.get('code')} {problem.get('errors', '')}")


def show(draft):
    content = draft["content"]
    print(f"\n{'=' * 78}\n{draft['code']}  {content['title']}  ({content['taskDepth']})\n")
    print("Áp dụng cho:", content["goalContext"])
    for condition in content["conditions"]:
        print(f"\n  {condition['ref']}. {condition['title']}\n      {condition['text']}")
    print("\nMinh chứng chấp nhận:", content["acceptedEvidence"])
    print("Giới hạn:", content["inferenceLimits"])
    for example in content["examples"]:
        print(f"\n  Ví dụ ({example['kind']}): {example['text']}")
    print("\nNguồn:")
    for source in content["sources"]:
        print(f"  - {source['title']} | {source['locator']} | {source['url'] or 'dự án tự viết'}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--site", default="https://eterate.dpdns.org")
    parser.add_argument("--version", default="1.0", help="label of the published version")
    parser.add_argument("codes", nargs="*", help="only these criteria, e.g. SWE-TST-01")
    options = parser.parse_args()

    api = Api(options.site)
    session, _ = api.call("POST", "/sessions", {"email": input("Email: ").strip(), "password": getpass.getpass("Mật khẩu: ")})
    api.token = session["accessToken"]
    try:
        if "operator" not in session["session"]["roles"]:
            sys.exit("Tài khoản này chưa có quyền quản trị tiêu chí.")
        role = input("Vai trò của bạn khi rà soát, ví dụ Thành viên nhóm: ").strip()
        page, _ = api.call("GET", "/catalog/criteria?limit=100")
        published = {item["code"] for item in page["items"]}
        for file in sorted(HERE.glob("*.json")):
            draft = json.loads(file.read_text(encoding="utf-8"))
            if options.codes and draft["code"] not in options.codes:
                continue
            if draft["code"] in published:
                print(f"\n{draft['code']}: đã công bố, bỏ qua.")
                continue
            show(draft)
            if input("\nBạn đã đọc kỹ và đồng ý công bố? Gõ dong y, hoặc Enter để bỏ qua: ").strip().lower() != "dong y":
                continue
            note = input("Ghi chú rà soát (bắt buộc): ").strip()
            if not note:
                print("Chưa có ghi chú, bỏ qua.")
                continue
            version, etag = api.call("POST", "/catalog/criteria", {**draft, "versionLabel": options.version})
            path = f"/catalog/versions/{version['criterionVersionId']}"
            review = {"outcome": "approved", "reviewerRole": role, "note": note}
            version, etag = api.call("POST", path + "/reviews", review, etag)
            api.call("POST", path + "/publish", {"reviewId": version["validReview"]["id"]}, etag)
            print(f"{draft['code']}: đã công bố, người rà soát {version['validReview']['reviewerName']}.")
    finally:
        api.call("DELETE", "/sessions/current")


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    main()
