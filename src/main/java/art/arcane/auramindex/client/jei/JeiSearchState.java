package art.arcane.auramindex.client.jei;

public interface JeiSearchState {
    interface Index {
        JeiSearchBinding auram$binding();
    }

    interface Filter {
        long auram$searchRevision();
    }
}
