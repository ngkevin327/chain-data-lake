import unittest

from replay_dag_id_guard import register_replay_dag_id, reset_replay_dag_ids_for_tests


class ReplayDagIdGuardTest(unittest.TestCase):
    def tearDown(self) -> None:
        reset_replay_dag_ids_for_tests()

    def test_first_succeeds(self) -> None:
        self.assertEqual(register_replay_dag_id("a"), "a")

    def test_duplicate_fails(self) -> None:
        _ = register_replay_dag_id("dup")
        with self.assertRaises(ValueError):
            register_replay_dag_id("dup")


if __name__ == "__main__":
    unittest.main()
