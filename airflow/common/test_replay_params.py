"""Unit tests for replay date bounds and month-end normalization."""
import unittest

from replay_params import (
    calendar_month_inclusive_range,
    enumerate_days_inclusive,
    normalize_inclusive_replay_bounds,
)


class ReplayBoundsTest(unittest.TestCase):
    def test_normalize_exclusive_month_end_to_inclusive(self) -> None:
        s, e = normalize_inclusive_replay_bounds("2021-01-10", "2021-02-01")
        self.assertEqual(s, "2021-01-10")
        self.assertEqual(e, "2021-01-31")

    def test_normalize_march_first_spans_feb(self) -> None:
        s, e = normalize_inclusive_replay_bounds("2021-02-05", "2021-03-01")
        self.assertEqual(e, "2021-02-28")

    def test_no_change_when_end_not_first(self) -> None:
        s, e = normalize_inclusive_replay_bounds("2021-01-10", "2021-01-20")
        self.assertEqual((s, e), ("2021-01-10", "2021-01-20"))

    def test_enumerate_respects_inclusive_end(self) -> None:
        days = enumerate_days_inclusive("2021-01-30", "2021-02-01")
        self.assertListEqual(
            days,
            ["2021-01-30", "2021-01-31", "2021-02-01"],
        )

    def test_calendar_month_feb_2020_leap(self) -> None:
        first, last = calendar_month_inclusive_range(2020, 2)
        self.assertEqual(first, "2020-02-01")
        self.assertEqual(last, "2020-02-29")


if __name__ == "__main__":
    unittest.main()
