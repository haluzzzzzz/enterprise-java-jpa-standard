package demo;



public record RegionQuery(long start, long end, int page, int size) {

    private static final int MAX_PAGE_SIZE = 100;



    public RegionQuery {

        if (start >= end) {

            throw new InvalidQuery("Start must precede end");

        }

        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {

            throw new InvalidQuery("Invalid page or size");

        }

        if ((long) page * size > Integer.MAX_VALUE) {

            throw new InvalidQuery("Offset exceeds JPA limit");

        }

    }



    public static final class InvalidQuery extends IllegalArgumentException {

        InvalidQuery(String message) {

            super(message);

        }

    }

}

