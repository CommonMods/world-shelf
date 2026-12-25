"""Exercise the scheduled release check without relying on external services."""
import io
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import patch
from urllib.error import HTTPError
from contextlib import redirect_stdout

import upstream


class ReleaseCheckTests(unittest.TestCase):
    def report(self, version):
        feeds = [
            b'{"latest":{"release":"' + version.encode() + b'"}}',
            b'[{"stable":false,"version":"dev"},{"stable":true,"version":"stable"}]',
            b'{"promos":{"1.20.1-recommended":"47"}}',
            b'<metadata><versioning><release>26</release></versioning></metadata>',
        ]
        with TemporaryDirectory() as folder:
            summary = Path(folder) / "report.md"
            output = io.StringIO()
            with patch.dict("os.environ", GITHUB_STEP_SUMMARY=str(summary)), \
                    patch.object(Path, "read_text", return_value='{"26.4": {"java": 25}}'), \
                    patch.object(upstream, "fetch", side_effect=feeds), redirect_stdout(output):
                upstream.main()
            return output.getvalue(), summary.read_text(encoding="utf-8")

    def test_tracked_version(self):
        log, summary = self.report("26.4")
        self.assertNotIn("::notice", log)
        self.assertIn("26.4 is in the build matrix", summary)
        self.assertIn("Fabric Loader stable", summary)

    def test_release_discovery_does_not_fail_or_claim_support(self):
        log, summary = self.report("26.4.1")
        self.assertIn("::notice", log)
        self.assertIn("26.4.1 needs a new adapter", summary)

    def test_invalid_feed_is_an_error(self):
        with patch.object(upstream, "fetch", return_value=b"not JSON"):
            with self.assertRaises(ValueError):
                upstream.main()

    def test_retries_transient_errors_only(self):
        url = "https://example.invalid/"
        with patch.object(upstream, "urlopen") as get, patch.object(upstream, "sleep"):
            get.side_effect = [TimeoutError(), io.BytesIO(b"ok")]
            self.assertEqual(upstream.fetch(url), b"ok")
            get.reset_mock()
            get.side_effect = HTTPError(url, 403, "Forbidden", {}, None)
            with self.assertRaises(HTTPError):
                upstream.fetch(url)
            self.assertEqual(get.call_count, 1)
            get.reset_mock()
            get.side_effect = TimeoutError()
            with self.assertRaises(TimeoutError):
                upstream.fetch(url)
            self.assertEqual(get.call_count, 3)


if __name__ == "__main__":
    unittest.main()
