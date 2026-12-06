import atf.governance.reports.SelectionEvidenceCli;

class SelectionEvidenceMain {
    public static void main(String[] args) throws java.io.IOException {
        int status = SelectionEvidenceCli.run(args, System.out);
        if (status != 0) System.exit(status);
    }
}
